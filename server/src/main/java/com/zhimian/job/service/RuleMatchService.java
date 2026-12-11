package com.zhimian.job.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhimian.job.entity.Job;
import com.zhimian.job.entity.JobSkill;
import com.zhimian.job.mapper.JobMapper;
import com.zhimian.job.mapper.JobSkillMapper;
import com.zhimian.resume.entity.ResumeBasic;
import com.zhimian.resume.entity.ResumeSkill;
import com.zhimian.resume.mapper.ResumeBasicMapper;
import com.zhimian.resume.mapper.ResumeSkillMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 管理端与投递使用的规则匹配（非 AI）。
 * 技能 70 + 经验 15 + 学历 15。
 */
@Service
public class RuleMatchService {

    private static final Map<String, Double> EXP_MIN_YEARS = Map.of(
            "不限", 0.0,
            "应届", 0.0,
            "1年以内", 0.5,
            "1-3年", 1.0,
            "3-5年", 3.0,
            "5年以上", 5.0
    );

    private static final Map<String, Integer> EDU_RANK = Map.of(
            "专科", 1, "本科", 2, "硕士", 3, "博士", 4
    );

    private final JobMapper jobMapper;
    private final JobSkillMapper jobSkillMapper;
    private final ResumeSkillMapper resumeSkillMapper;
    private final ResumeBasicMapper resumeBasicMapper;

    public RuleMatchService(JobMapper jobMapper, JobSkillMapper jobSkillMapper,
                            ResumeSkillMapper resumeSkillMapper, ResumeBasicMapper resumeBasicMapper) {
        this.jobMapper = jobMapper;
        this.jobSkillMapper = jobSkillMapper;
        this.resumeSkillMapper = resumeSkillMapper;
        this.resumeBasicMapper = resumeBasicMapper;
    }

    public record Detail(int total, int skill, int experience, int education,
                         List<String> hits, List<String> gaps) {
    }

    /**
     * 职位没有必备技能或不存在时返回 null。
     */
    public Integer score(Long jobId, Long resumeId) {
        Detail d = detail(jobId, resumeId);
        return d == null ? null : d.total();
    }

    public Detail detail(Long jobId, Long resumeId) {
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            return null;
        }
        List<String> required = jobSkillMapper.selectList(new LambdaQueryWrapper<JobSkill>()
                        .eq(JobSkill::getJobId, jobId)
                        .eq(JobSkill::getRequired, true))
                .stream().map(s -> s.getSkillName().toLowerCase()).toList();
        if (required.isEmpty()) {
            return null;
        }

        List<String> own = resumeSkillMapper.selectList(new LambdaQueryWrapper<ResumeSkill>()
                        .eq(ResumeSkill::getResumeId, resumeId))
                .stream().map(s -> s.getSkillName() == null ? "" : s.getSkillName().toLowerCase()).toList();

        List<String> hits = new ArrayList<>();
        List<String> gaps = new ArrayList<>();
        for (String r : required) {
            if (own.contains(r)) {
                hits.add(r);
            } else {
                gaps.add(r);
            }
        }

        int skill = (int) Math.round(hits.size() * 100.0 / required.size());

        ResumeBasic basic = resumeBasicMapper.selectById(resumeId);
        int exp = experienceScore(job.getExpRequired(), basic == null ? null : basic.getYearsExp());
        int edu = educationScore(job.getEducationRequired(), basic == null ? null : basic.getEducationLevel());

        int total = (int) Math.round(skill * 0.70 + exp * 0.15 + edu * 0.15);
        return new Detail(total, skill, exp, edu, hits, gaps);
    }

    private int experienceScore(String required, BigDecimal years) {
        double need = EXP_MIN_YEARS.getOrDefault(required == null ? "不限" : required, 0.0);
        double have = years == null ? 0 : years.doubleValue();
        double diff = need - have;
        if (diff <= 0) {
            return 100;
        }
        if (diff <= 1) {
            return 60;
        }
        if (diff <= 2) {
            return 30;
        }
        return 0;
    }

    private int educationScore(String required, String own) {
        if (required == null || "不限".equals(required)) {
            return 100;
        }
        Integer need = EDU_RANK.get(required);
        Integer have = EDU_RANK.get(own);
        if (need == null) {
            return 100;
        }
        if (have == null) {
            return 30;
        }
        int diff = need - have;
        if (diff <= 0) {
            return 100;
        }
        if (diff == 1) {
            return 50;
        }
        return 0;
    }
}