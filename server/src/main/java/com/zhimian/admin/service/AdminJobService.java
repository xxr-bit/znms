package com.zhimian.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhimian.admin.dto.AdminJobVO;
import com.zhimian.admin.dto.ApplicantVO;
import com.zhimian.admin.dto.JobUpsertRequest;
import com.zhimian.admin.support.AdminAuth;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.PageVO;
import com.zhimian.job.entity.Job;
import com.zhimian.job.entity.JobApplication;
import com.zhimian.job.entity.JobSkill;
import com.zhimian.job.mapper.JobApplicationMapper;
import com.zhimian.job.mapper.JobMapper;
import com.zhimian.job.mapper.JobSkillMapper;
import com.zhimian.resume.entity.ResumeBasic;
import com.zhimian.resume.mapper.ResumeBasicMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminJobService {

    private final AdminAuth adminAuth;
    private final JobMapper jobMapper;
    private final JobSkillMapper jobSkillMapper;
    private final JobApplicationMapper applicationMapper;
    private final ResumeBasicMapper resumeBasicMapper;
    private final JdbcTemplate jdbcTemplate;

    public AdminJobService(AdminAuth adminAuth, JobMapper jobMapper, JobSkillMapper jobSkillMapper,
                           JobApplicationMapper applicationMapper, ResumeBasicMapper resumeBasicMapper,
                           JdbcTemplate jdbcTemplate) {
        this.adminAuth = adminAuth;
        this.jobMapper = jobMapper;
        this.jobSkillMapper = jobSkillMapper;
        this.applicationMapper = applicationMapper;
        this.resumeBasicMapper = resumeBasicMapper;
        this.jdbcTemplate = jdbcTemplate;
    }

    public PageVO<AdminJobVO> list(String status, int pageNo, int size) {
        Long companyId = adminAuth.requireRecruiter().companyId();
        LambdaQueryWrapper<Job> qw = new LambdaQueryWrapper<Job>()
                .eq(Job::getCompanyId, companyId)
                .isNull(Job::getDeletedAt)
                .orderByDesc(Job::getUpdatedAt);
        if (status != null && !status.isBlank()) {
            qw.eq(Job::getStatus, status.trim());
        }
        Page<Job> page = jobMapper.selectPage(new Page<>(pageNo, size), qw);
        List<AdminJobVO> list = new ArrayList<>();
        for (Job job : page.getRecords()) {
            list.add(toVO(job, false));
        }
        return PageVO.of(list, page.getTotal(), pageNo, size);
    }

    public AdminJobVO get(Long id) {
        Long companyId = adminAuth.requireRecruiter().companyId();
        Job job = requireOwnedJob(companyId, id);
        return toVO(job, true);
    }

    @Transactional
    public AdminJobVO create(JobUpsertRequest req) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        if (req.getTitle() == null || req.getTitle().isBlank()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "职位名称不能为空");
        }
        if (req.getDescription() == null || req.getDescription().isBlank()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "JD 内容不能为空");
        }
        if (req.getSalaryMin() != null && req.getSalaryMax() != null
                && req.getSalaryMax() < req.getSalaryMin()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "最高薪资不能低于最低薪资");
        }
        String status = req.getStatus() == null || req.getStatus().isBlank() ? "ONLINE" : req.getStatus();
        if (!"ONLINE".equals(status) && !"DRAFT".equals(status)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "状态只能是 ONLINE 或 DRAFT");
        }

        Job job = new Job();
        job.setCompanyId(ctx.companyId());
        job.setPublisherId(ctx.userId());
        applyFields(job, req);
        job.setStatus(status);
        job.setViewCount(0);
        job.setApplyCount(0);
        job.setPublishedAt("ONLINE".equals(status) ? LocalDateTime.now() : null);
        jobMapper.insert(job);
        saveSkills(job.getId(), req.getSkills());

        return toVO(jobMapper.selectById(job.getId()), true);
    }

    @Transactional
    public AdminJobVO update(Long id, JobUpsertRequest req) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        Job job = requireOwnedJob(ctx.companyId(), id);
        if ("DELETED".equals(job.getStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "已删除的职位不能编辑");
        }
        if (req.getSalaryMin() != null && req.getSalaryMax() != null
                && req.getSalaryMax() < req.getSalaryMin()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "最高薪资不能低于最低薪资");
        }

        LambdaUpdateWrapper<Job> uw = new LambdaUpdateWrapper<Job>().eq(Job::getId, id);
        boolean any = false;
        if (req.getTitle() != null && !req.getTitle().isBlank()) {
            uw.set(Job::getTitle, req.getTitle().trim());
            any = true;
        }
        if (req.getDescription() != null) {
            uw.set(Job::getDescription, req.getDescription());
            any = true;
        }
        if (req.getCity() != null) {
            uw.set(Job::getCity, req.getCity());
            any = true;
        }
        if (req.getSalaryMin() != null) {
            uw.set(Job::getSalaryMin, req.getSalaryMin());
            any = true;
        }
        if (req.getSalaryMax() != null) {
            uw.set(Job::getSalaryMax, req.getSalaryMax());
            any = true;
        }
        if (req.getExpRequired() != null) {
            uw.set(Job::getExpRequired, req.getExpRequired());
            any = true;
        }
        if (req.getEducationRequired() != null) {
            uw.set(Job::getEducationRequired, req.getEducationRequired());
            any = true;
        }
        if (req.getHeadcount() != null) {
            uw.set(Job::getHeadcount, req.getHeadcount());
            any = true;
        }
        if (any) {
            jobMapper.update(null, uw);
        }
        if (req.getSkills() != null) {
            saveSkills(id, req.getSkills());
        }
        return toVO(jobMapper.selectById(id), true);
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        Job job = requireOwnedJob(ctx.companyId(), id);
        if (!"ONLINE".equals(status) && !"OFFLINE".equals(status)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "状态只能是 ONLINE 或 OFFLINE");
        }
        if ("DELETED".equals(job.getStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "已删除的职位不能上下架");
        }
        LambdaUpdateWrapper<Job> uw = new LambdaUpdateWrapper<Job>()
                .eq(Job::getId, id)
                .set(Job::getStatus, status);
        if ("ONLINE".equals(status) && job.getPublishedAt() == null) {
            uw.set(Job::getPublishedAt, LocalDateTime.now());
        }
        jobMapper.update(null, uw);
    }

    @Transactional
    public void delete(Long id) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        requireOwnedJob(ctx.companyId(), id);
        jobMapper.update(null, new LambdaUpdateWrapper<Job>()
                .eq(Job::getId, id)
                .set(Job::getStatus, "DELETED")
                .set(Job::getDeletedAt, LocalDateTime.now()));
    }

    public PageVO<ApplicantVO> applications(Long jobId, int pageNo, int size, String status) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        requireOwnedJob(ctx.companyId(), jobId);

        LambdaQueryWrapper<JobApplication> qw = new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getJobId, jobId)
                .orderByDesc(JobApplication::getCreatedAt);
        if (status != null && !status.isBlank()) {
            qw.eq(JobApplication::getStatus, status.trim());
        }
        Page<JobApplication> page = applicationMapper.selectPage(new Page<>(pageNo, size), qw);
        List<ApplicantVO> list = new ArrayList<>();
        for (JobApplication a : page.getRecords()) {
            ApplicantVO vo = new ApplicantVO();
            vo.setId(a.getId());
            vo.setSeekerId(a.getSeekerId());
            vo.setResumeId(a.getResumeId());
            // 招聘方查看投递后，SUBMITTED → VIEWED，并通知求职者
            if ("SUBMITTED".equals(a.getStatus())) {
                applicationMapper.update(null, new LambdaUpdateWrapper<JobApplication>()
                        .eq(JobApplication::getId, a.getId())
                        .set(JobApplication::getStatus, "VIEWED"));
                a.setStatus("VIEWED");
                try {
                    jdbcTemplate.update(
                            "INSERT INTO sys_notification(user_id, type, title, content, biz_type, biz_id) "
                                    + "VALUES(?,?,?,?,?,?)",
                            a.getSeekerId(), "APPLICATION_VIEWED", "简历已被查看",
                            "你的投递已被招聘方查看", "APPLICATION", a.getId());
                } catch (Exception ignored) {
                }
            }
            vo.setStatus(a.getStatus());
            vo.setMatchScore(a.getMatchScore());
            vo.setCreatedAt(a.getCreatedAt());
            ResumeBasic basic = resumeBasicMapper.selectById(a.getResumeId());
            vo.setSeekerName(maskName(basic == null ? null : basic.getFullName()));
            list.add(vo);
        }
        return PageVO.of(list, page.getTotal(), pageNo, size);
    }

    private Job requireOwnedJob(Long companyId, Long id) {
        Job job = jobMapper.selectById(id);
        if (job == null || job.getDeletedAt() != null || !companyId.equals(job.getCompanyId())) {
            throw new BizException(ErrorCode.NOT_FOUND, "职位不存在");
        }
        return job;
    }

    private void applyFields(Job job, JobUpsertRequest req) {
        job.setTitle(req.getTitle().trim());
        job.setDescription(req.getDescription());
        job.setCity(req.getCity());
        job.setSalaryMin(req.getSalaryMin());
        job.setSalaryMax(req.getSalaryMax());
        job.setExpRequired(req.getExpRequired());
        job.setEducationRequired(req.getEducationRequired());
        job.setHeadcount(req.getHeadcount());
    }

    private void saveSkills(Long jobId, List<String> skills) {
        jobSkillMapper.delete(new LambdaQueryWrapper<JobSkill>().eq(JobSkill::getJobId, jobId));
        if (skills == null) {
            return;
        }
        int count = 0;
        for (String s : skills) {
            if (s == null || s.isBlank()) {
                continue;
            }
            if (++count > 15) {
                break;
            }
            JobSkill skill = new JobSkill();
            skill.setJobId(jobId);
            skill.setSkillName(s.trim());
            skill.setRequired(true);
            jobSkillMapper.insert(skill);
        }
    }

    private AdminJobVO toVO(Job job, boolean withDetail) {
        AdminJobVO vo = new AdminJobVO();
        vo.setId(job.getId());
        vo.setTitle(job.getTitle());
        vo.setCity(job.getCity());
        vo.setSalaryMin(job.getSalaryMin());
        vo.setSalaryMax(job.getSalaryMax());
        vo.setExpRequired(job.getExpRequired());
        vo.setEducationRequired(job.getEducationRequired());
        vo.setHeadcount(job.getHeadcount());
        vo.setStatus(job.getStatus());
        vo.setApplyCount(job.getApplyCount() == null ? 0 : job.getApplyCount());
        vo.setViewCount(job.getViewCount() == null ? 0 : job.getViewCount());
        vo.setPublishedAt(job.getPublishedAt());
        vo.setUpdatedAt(job.getUpdatedAt());
        if (withDetail) {
            vo.setDescription(job.getDescription());
            vo.setSkills(jobSkillMapper.selectList(new LambdaQueryWrapper<JobSkill>()
                            .eq(JobSkill::getJobId, job.getId()))
                    .stream().map(JobSkill::getSkillName).toList());
        }
        Long invitations = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM invitation WHERE job_id=?", Long.class, job.getId());
        vo.setInvitationCount(invitations == null ? 0 : invitations.intValue());
        return vo;
    }

    private String maskName(String name) {
        if (name == null || name.isBlank()) {
            return "匿名";
        }
        return name.charAt(0) + "*";
    }
}