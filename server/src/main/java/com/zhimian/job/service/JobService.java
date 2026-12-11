package com.zhimian.job.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.PageVO;
import com.zhimian.job.dto.ApplicationVO;
import com.zhimian.job.dto.CompanyBrief;
import com.zhimian.job.dto.JobBriefVO;
import com.zhimian.job.dto.JobDetailVO;
import com.zhimian.job.entity.Company;
import com.zhimian.job.entity.Job;
import com.zhimian.job.entity.JobApplication;
import com.zhimian.job.entity.JobSkill;
import com.zhimian.job.mapper.CompanyMapper;
import com.zhimian.job.mapper.JobApplicationMapper;
import com.zhimian.job.mapper.JobMapper;
import com.zhimian.job.mapper.JobSkillMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class JobService {

    private final JobMapper jobMapper;
    private final JobSkillMapper jobSkillMapper;
    private final CompanyMapper companyMapper;
    private final JobApplicationMapper applicationMapper;

    public JobService(JobMapper jobMapper, JobSkillMapper jobSkillMapper,
                      CompanyMapper companyMapper, JobApplicationMapper applicationMapper) {
        this.jobMapper = jobMapper;
        this.jobSkillMapper = jobSkillMapper;
        this.companyMapper = companyMapper;
        this.applicationMapper = applicationMapper;
    }

    public PageVO<JobBriefVO> page(Long userId, int pageNo, int size, String keyword,
                                   String city, String expRequired) {
        LambdaQueryWrapper<Job> qw = new LambdaQueryWrapper<Job>()
                .eq(Job::getStatus, "ONLINE")
                .isNull(Job::getDeletedAt);
        if (city != null && !city.isBlank()) {
            qw.eq(Job::getCity, city.trim());
        }
        if (expRequired != null && !expRequired.isBlank()) {
            qw.eq(Job::getExpRequired, expRequired.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.trim();
            List<Long> skillJobIds = jobSkillMapper.selectList(new LambdaQueryWrapper<JobSkill>()
                            .like(JobSkill::getSkillName, kw))
                    .stream().map(JobSkill::getJobId).distinct().toList();
            qw.and(w -> {
                w.like(Job::getTitle, kw);
                if (!skillJobIds.isEmpty()) {
                    w.or().in(Job::getId, skillJobIds);
                }
            });
        }
        qw.orderByDesc(Job::getPublishedAt).orderByDesc(Job::getId);

        Page<Job> page = jobMapper.selectPage(new Page<>(pageNo, size), qw);
        List<JobBriefVO> list = toBriefList(userId, page.getRecords());
        return PageVO.of(list, page.getTotal(), pageNo, size);
    }

    public JobDetailVO detail(Long userId, Long id) {
        Job job = jobMapper.selectById(id);
        if (job == null || job.getDeletedAt() != null || !"ONLINE".equals(job.getStatus())) {
            throw new BizException(ErrorCode.NOT_FOUND, "职位不存在或已下架");
        }
        jobMapper.update(null, new LambdaUpdateWrapper<Job>()
                .eq(Job::getId, id)
                .setSql("view_count = view_count + 1"));

        List<JobBriefVO> brief = toBriefList(userId, List.of(job));
        JobBriefVO b = brief.get(0);

        JobDetailVO vo = new JobDetailVO();
        vo.setId(b.getId());
        vo.setTitle(b.getTitle());
        vo.setCompany(b.getCompany());
        vo.setCity(b.getCity());
        vo.setSalaryMin(b.getSalaryMin());
        vo.setSalaryMax(b.getSalaryMax());
        vo.setExpRequired(b.getExpRequired());
        vo.setEducationRequired(b.getEducationRequired());
        vo.setSkills(b.getSkills());
        vo.setPublishedAt(b.getPublishedAt());
        vo.setApplied(b.getApplied());
        vo.setApplicationStatus(b.getApplicationStatus());
        vo.setDescription(job.getDescription());
        vo.setHeadcount(job.getHeadcount());
        return vo;
    }

    private List<JobBriefVO> toBriefList(Long userId, List<Job> jobs) {
        if (jobs.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> jobIds = jobs.stream().map(Job::getId).toList();
        List<Long> companyIds = jobs.stream().map(Job::getCompanyId).distinct().toList();

        Map<Long, Company> companies = companyMapper.selectBatchIds(companyIds).stream()
                .collect(Collectors.toMap(Company::getId, c -> c));

        Map<Long, List<String>> skills = new HashMap<>();
        for (JobSkill s : jobSkillMapper.selectList(new LambdaQueryWrapper<JobSkill>()
                .in(JobSkill::getJobId, jobIds))) {
            skills.computeIfAbsent(s.getJobId(), k -> new ArrayList<>()).add(s.getSkillName());
        }

        Map<Long, JobApplication> applications = new HashMap<>();
        if (userId != null) {
            for (JobApplication a : applicationMapper.selectList(new LambdaQueryWrapper<JobApplication>()
                    .eq(JobApplication::getSeekerId, userId)
                    .in(JobApplication::getJobId, jobIds))) {
                applications.put(a.getJobId(), a);
            }
        }

        List<JobBriefVO> result = new ArrayList<>();
        for (Job job : jobs) {
            JobBriefVO vo = new JobBriefVO();
            vo.setId(job.getId());
            vo.setTitle(job.getTitle());
            vo.setCity(job.getCity());
            vo.setSalaryMin(job.getSalaryMin());
            vo.setSalaryMax(job.getSalaryMax());
            vo.setExpRequired(job.getExpRequired());
            vo.setEducationRequired(job.getEducationRequired());
            vo.setPublishedAt(job.getPublishedAt());
            vo.setSkills(skills.getOrDefault(job.getId(), Collections.emptyList()));

            Company c = companies.get(job.getCompanyId());
            if (c != null) {
                CompanyBrief cb = new CompanyBrief();
                cb.setId(c.getId());
                cb.setName(c.getName());
                cb.setIndustry(c.getIndustry());
                cb.setScale(c.getScale());
                cb.setCity(c.getCity());
                vo.setCompany(cb);
            }

            JobApplication a = applications.get(job.getId());
            if (a != null && !"WITHDRAWN".equals(a.getStatus())) {
                vo.setApplied(true);
                vo.setApplicationStatus(a.getStatus());
            }
            result.add(vo);
        }
        return result;
    }
}