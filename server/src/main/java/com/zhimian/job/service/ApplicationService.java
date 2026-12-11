package com.zhimian.job.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.PageVO;
import com.zhimian.job.dto.ApplicationVO;
import com.zhimian.job.entity.Company;
import com.zhimian.job.entity.Job;
import com.zhimian.job.entity.JobApplication;
import com.zhimian.job.mapper.CompanyMapper;
import com.zhimian.job.mapper.JobApplicationMapper;
import com.zhimian.job.mapper.JobMapper;
import com.zhimian.resume.entity.Resume;
import com.zhimian.resume.mapper.ResumeMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private final JobApplicationMapper applicationMapper;
    private final JobMapper jobMapper;
    private final CompanyMapper companyMapper;
    private final ResumeMapper resumeMapper;
    private final RuleMatchService ruleMatchService;
    private final JdbcTemplate jdbcTemplate;

    public ApplicationService(JobApplicationMapper applicationMapper, JobMapper jobMapper,
                              CompanyMapper companyMapper, ResumeMapper resumeMapper,
                              RuleMatchService ruleMatchService, JdbcTemplate jdbcTemplate) {
        this.applicationMapper = applicationMapper;
        this.jobMapper = jobMapper;
        this.companyMapper = companyMapper;
        this.resumeMapper = resumeMapper;
        this.ruleMatchService = ruleMatchService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public ApplicationVO apply(Long userId, Long jobId, Long resumeId) {
        Job job = jobMapper.selectById(jobId);
        if (job == null || job.getDeletedAt() != null || !"ONLINE".equals(job.getStatus())) {
            throw new BizException(ErrorCode.NOT_FOUND, "职位不存在或已下架");
        }
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null || resume.getDeletedAt() != null || !resume.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "简历不存在");
        }
        if (!"SUCCESS".equals(resume.getParseStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "简历尚未解析成功，暂不能投递");
        }

        JobApplication existing = applicationMapper.selectOne(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getJobId, jobId)
                .eq(JobApplication::getSeekerId, userId));

        Integer score = ruleMatchService.score(jobId, resumeId);

        if (existing != null) {
            if (!"WITHDRAWN".equals(existing.getStatus())) {
                throw new BizException(ErrorCode.DUPLICATE, "已投递过该职位");
            }
            applicationMapper.update(null, new LambdaUpdateWrapper<JobApplication>()
                    .eq(JobApplication::getId, existing.getId())
                    .set(JobApplication::getStatus, "SUBMITTED")
                    .set(JobApplication::getResumeId, resumeId)
                    .set(JobApplication::getMatchScore, score));
            existing.setStatus("SUBMITTED");
            existing.setResumeId(resumeId);
            existing.setMatchScore(score);
            return toVO(existing);
        }

        JobApplication app = new JobApplication();
        app.setJobId(jobId);
        app.setSeekerId(userId);
        app.setResumeId(resumeId);
        app.setStatus("SUBMITTED");
        app.setMatchScore(score);
        applicationMapper.insert(app);

        jobMapper.update(null, new LambdaUpdateWrapper<Job>()
                .eq(Job::getId, jobId)
                .setSql("apply_count = apply_count + 1"));

        if (job.getPublisherId() != null) {
            jdbcTemplate.update(
                    "INSERT INTO sys_notification(user_id, type, title, content, biz_type, biz_id) "
                            + "VALUES(?,?,?,?,?,?)",
                    job.getPublisherId(), "APPLICATION_RECEIVED",
                    "收到新的投递", "有求职者投递了「" + job.getTitle() + "」",
                    "APPLICATION", app.getId());
        }

        JobApplication saved = applicationMapper.selectById(app.getId());
        return toVO(saved == null ? app : saved);
    }

    public PageVO<ApplicationVO> list(Long userId, int pageNo, int size, String status) {
        LambdaQueryWrapper<JobApplication> qw = new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getSeekerId, userId)
                .orderByDesc(JobApplication::getCreatedAt);
        if (status != null && !status.isBlank()) {
            qw.eq(JobApplication::getStatus, status.trim());
        }
        Page<JobApplication> page = applicationMapper.selectPage(new Page<>(pageNo, size), qw);
        List<ApplicationVO> list = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageVO.of(list, page.getTotal(), pageNo, size);
    }

    @Transactional
    public void withdraw(Long userId, Long id) {
        JobApplication app = applicationMapper.selectById(id);
        if (app == null || !app.getSeekerId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "投递记录不存在");
        }
        if (!"SUBMITTED".equals(app.getStatus()) && !"VIEWED".equals(app.getStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "当前状态不可撤回");
        }
        applicationMapper.update(null, new LambdaUpdateWrapper<JobApplication>()
                .eq(JobApplication::getId, id)
                .set(JobApplication::getStatus, "WITHDRAWN"));
    }

    private ApplicationVO toVO(JobApplication app) {
        ApplicationVO vo = new ApplicationVO();
        vo.setId(app.getId());
        vo.setResumeId(app.getResumeId());
        vo.setStatus(app.getStatus());
        vo.setMatchScore(app.getMatchScore());
        vo.setCreatedAt(app.getCreatedAt());
        vo.setUpdatedAt(app.getUpdatedAt());

        Job job = jobMapper.selectById(app.getJobId());
        if (job != null) {
            ApplicationVO.JobSummary js = new ApplicationVO.JobSummary();
            js.setId(job.getId());
            js.setTitle(job.getTitle());
            Company c = companyMapper.selectById(job.getCompanyId());
            if (c != null) {
                ApplicationVO.CompanySummary cs = new ApplicationVO.CompanySummary();
                cs.setId(c.getId());
                cs.setName(c.getName());
                js.setCompany(cs);
            }
            vo.setJob(js);
        }
        return vo;
    }
}