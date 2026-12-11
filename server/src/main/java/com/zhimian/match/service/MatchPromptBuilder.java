package com.zhimian.match.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhimian.ai.AiClient;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.resume.entity.Resume;
import com.zhimian.resume.entity.ResumeBasic;
import com.zhimian.resume.entity.ResumeExperience;
import com.zhimian.resume.entity.ResumeProject;
import com.zhimian.resume.entity.ResumeSkill;
import com.zhimian.resume.mapper.ResumeBasicMapper;
import com.zhimian.resume.mapper.ResumeExperienceMapper;
import com.zhimian.resume.mapper.ResumeMapper;
import com.zhimian.resume.mapper.ResumeProjectMapper;
import com.zhimian.resume.mapper.ResumeSkillMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MatchPromptBuilder {

    private final ResumeMapper resumeMapper;
    private final ResumeBasicMapper basicMapper;
    private final ResumeSkillMapper skillMapper;
    private final ResumeProjectMapper projectMapper;
    private final ResumeExperienceMapper experienceMapper;

    public MatchPromptBuilder(ResumeMapper resumeMapper, ResumeBasicMapper basicMapper,
                              ResumeSkillMapper skillMapper, ResumeProjectMapper projectMapper,
                              ResumeExperienceMapper experienceMapper) {
        this.resumeMapper = resumeMapper;
        this.basicMapper = basicMapper;
        this.skillMapper = skillMapper;
        this.projectMapper = projectMapper;
        this.experienceMapper = experienceMapper;
    }

    public String buildResumeSummary(Long resumeId) {
        Resume r = resumeMapper.selectById(resumeId);
        if (r == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "简历不存在");
        }
        ResumeBasic b = basicMapper.selectById(resumeId);
        StringBuilder sb = new StringBuilder();

        if (b != null) {
            sb.append("姓名：").append(nullToDash(b.getFullName())).append('\n');
            sb.append("学历：").append(nullToDash(b.getEducationLevel())).append('\n');
            sb.append("年限：").append(b.getYearsExp() == null ? "未知" : b.getYearsExp()).append('\n');
            sb.append("求职意向：").append(nullToDash(b.getJobIntention())).append('\n');
            if (b.getSelfEvaluation() != null && !b.getSelfEvaluation().isBlank()) {
                sb.append("自我评价：").append(truncate(b.getSelfEvaluation(), 200)).append('\n');
            }
        }

        List<ResumeSkill> skills = skillMapper.selectList(new LambdaQueryWrapper<ResumeSkill>()
                .eq(ResumeSkill::getResumeId, resumeId));
        if (!skills.isEmpty()) {
            sb.append("技能：").append(String.join("、",
                    skills.stream().map(ResumeSkill::getSkillName).toList())).append('\n');
        }

        List<ResumeProject> projects = projectMapper.selectList(new LambdaQueryWrapper<ResumeProject>()
                .eq(ResumeProject::getResumeId, resumeId).orderByAsc(ResumeProject::getSortOrder));
        for (ResumeProject p : projects) {
            sb.append("项目：").append(nullToDash(p.getProjectName()))
                    .append("（").append(nullToDash(p.getRoleName())).append("）")
                    .append(' ').append(truncate(p.getDescription(), 200)).append('\n');
        }

        List<ResumeExperience> exps = experienceMapper.selectList(new LambdaQueryWrapper<ResumeExperience>()
                .eq(ResumeExperience::getResumeId, resumeId).orderByAsc(ResumeExperience::getSortOrder));
        for (ResumeExperience e : exps) {
            sb.append("经历：").append(nullToDash(e.getCompany()))
                    .append(" - ").append(nullToDash(e.getPosition()))
                    .append(' ').append(truncate(e.getDescription(), 150)).append('\n');
        }
        return sb.toString();
    }

    private String nullToDash(String s) {
        return s == null || s.isBlank() ? "未填写" : s;
    }

    private String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() > max ? s.substring(0, max) : s;
    }
}