package com.zhimian.resume.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zhimian.resume.dto.ResumeExtraction;
import com.zhimian.resume.entity.Resume;
import com.zhimian.resume.entity.ResumeBasic;
import com.zhimian.resume.entity.ResumeEducation;
import com.zhimian.resume.entity.ResumeExperience;
import com.zhimian.resume.entity.ResumeProject;
import com.zhimian.resume.entity.ResumeSkill;
import com.zhimian.resume.mapper.ResumeBasicMapper;
import com.zhimian.resume.mapper.ResumeEducationMapper;
import com.zhimian.resume.mapper.ResumeExperienceMapper;
import com.zhimian.resume.mapper.ResumeMapper;
import com.zhimian.resume.mapper.ResumeProjectMapper;
import com.zhimian.resume.mapper.ResumeSkillMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ResumeParseService {

    private static final Logger log = LoggerFactory.getLogger(ResumeParseService.class);

    private final ResumeMapper resumeMapper;
    private final ResumeBasicMapper basicMapper;
    private final ResumeEducationMapper educationMapper;
    private final ResumeExperienceMapper experienceMapper;
    private final ResumeProjectMapper projectMapper;
    private final ResumeSkillMapper skillMapper;
    private final ResumeTextExtractor textExtractor;
    private final ResumeAiExtractor aiExtractor;
    private final JdbcTemplate jdbcTemplate;

    public ResumeParseService(ResumeMapper resumeMapper,
                              ResumeBasicMapper basicMapper,
                              ResumeEducationMapper educationMapper,
                              ResumeExperienceMapper experienceMapper,
                              ResumeProjectMapper projectMapper,
                              ResumeSkillMapper skillMapper,
                              ResumeTextExtractor textExtractor,
                              ResumeAiExtractor aiExtractor,
                              JdbcTemplate jdbcTemplate) {
        this.resumeMapper = resumeMapper;
        this.basicMapper = basicMapper;
        this.educationMapper = educationMapper;
        this.experienceMapper = experienceMapper;
        this.projectMapper = projectMapper;
        this.skillMapper = skillMapper;
        this.textExtractor = textExtractor;
        this.aiExtractor = aiExtractor;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void parse(Long resumeId) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null || resume.getDeletedAt() != null) {
            return;
        }
        try {
            resumeMapper.update(null, new LambdaUpdateWrapper<Resume>()
                    .eq(Resume::getId, resumeId)
                    .set(Resume::getParseStatus, "PARSING")
                    .set(Resume::getParseError, null));

            Path path = Paths.get(resume.getFilePath());
            String text = Files.exists(path)
                    ? textExtractor.extract(path, resume.getFileType())
                    : "";

            if (text == null || text.isBlank()) {
                fail(resumeId, "未能从文件中提取文本，请手动填写");
                return;
            }

            ResumeExtraction extraction = aiExtractor.extract(text);
            saveStructure(resumeId, extraction);

            resumeMapper.update(null, new LambdaUpdateWrapper<Resume>()
                    .eq(Resume::getId, resumeId)
                    .set(Resume::getRawText, text.length() > 20000 ? text.substring(0, 20000) : text)
                    .set(Resume::getParseStatus, "SUCCESS")
                    .set(Resume::getParseError, null)
                    .set(Resume::getCompletenessScore, computeCompleteness(resumeId)));

            notify(resume.getUserId(), resumeId, "简历解析完成",
                    "「" + resume.getTitle() + "」已解析完成，可以查看与编辑");
        } catch (Exception e) {
            log.warn("简历解析失败 resumeId={}: {}", resumeId, e.getMessage());
            fail(resumeId, e.getMessage());
        }
    }

    private void fail(Long resumeId, String message) {
        String msg = message == null ? "解析失败" : message;
        if (msg.length() > 480) {
            msg = msg.substring(0, 480);
        }
        resumeMapper.update(null, new LambdaUpdateWrapper<Resume>()
                .eq(Resume::getId, resumeId)
                .set(Resume::getParseStatus, "FAILED")
                .set(Resume::getParseError, msg));
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume != null) {
            notify(resume.getUserId(), resumeId, "简历解析失败",
                    "「" + resume.getTitle() + "」自动解析失败，请手动填写");
        }
    }

    private void notify(Long userId, Long resumeId, String title, String content) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO sys_notification(user_id, type, title, content, biz_type, biz_id) "
                            + "VALUES(?,?,?,?,?,?)",
                    userId, "RESUME_PARSE_DONE", title, content, "RESUME", resumeId);
        } catch (Exception ignored) {
        }
    }

    @Transactional
    public void saveStructure(Long resumeId, ResumeExtraction ex) {
        basicMapper.delete(new LambdaQueryWrapper<ResumeBasic>().eq(ResumeBasic::getResumeId, resumeId));
        educationMapper.delete(new LambdaQueryWrapper<ResumeEducation>().eq(ResumeEducation::getResumeId, resumeId));
        experienceMapper.delete(new LambdaQueryWrapper<ResumeExperience>().eq(ResumeExperience::getResumeId, resumeId));
        projectMapper.delete(new LambdaQueryWrapper<ResumeProject>().eq(ResumeProject::getResumeId, resumeId));
        skillMapper.delete(new LambdaQueryWrapper<ResumeSkill>().eq(ResumeSkill::getResumeId, resumeId));

        if (ex.getBasic() != null) {
            ResumeBasic b = new ResumeBasic();
            b.setResumeId(resumeId);
            b.setFullName(ex.getBasic().getFullName());
            b.setPhone(ex.getBasic().getPhone());
            b.setEmail(ex.getBasic().getEmail());
            b.setCity(ex.getBasic().getCity());
            b.setYearsExp(ex.getBasic().getYearsExp());
            b.setEducationLevel(ex.getBasic().getEducationLevel());
            b.setJobIntention(ex.getBasic().getJobIntention());
            b.setSelfEvaluation(ex.getBasic().getSelfEvaluation());
            basicMapper.insert(b);
        }

        int i = 0;
        for (ResumeExtraction.Education e : ex.getEducations()) {
            ResumeEducation entity = new ResumeEducation();
            entity.setResumeId(resumeId);
            entity.setSchool(e.getSchool());
            entity.setMajor(e.getMajor());
            entity.setDegree(e.getDegree());
            entity.setStartDate(e.getStartDate());
            entity.setEndDate(e.getEndDate());
            entity.setDescription(e.getDescription());
            entity.setSortOrder(i++);
            educationMapper.insert(entity);
        }

        i = 0;
        for (ResumeExtraction.Experience e : ex.getExperiences()) {
            ResumeExperience entity = new ResumeExperience();
            entity.setResumeId(resumeId);
            entity.setCompany(e.getCompany());
            entity.setPosition(e.getPosition());
            entity.setStartDate(e.getStartDate());
            entity.setEndDate(e.getEndDate());
            entity.setDescription(e.getDescription());
            entity.setAchievements(e.getAchievements());
            entity.setSortOrder(i++);
            experienceMapper.insert(entity);
        }

        i = 0;
        for (ResumeExtraction.Project p : ex.getProjects()) {
            ResumeProject entity = new ResumeProject();
            entity.setResumeId(resumeId);
            entity.setProjectName(p.getProjectName());
            entity.setRoleName(p.getRoleName());
            entity.setStartDate(p.getStartDate());
            entity.setEndDate(p.getEndDate());
            entity.setDescription(p.getDescription());
            entity.setTechStack(p.getTechStack());
            entity.setAchievements(p.getAchievements());
            entity.setSortOrder(i++);
            projectMapper.insert(entity);
        }

        i = 0;
        for (ResumeExtraction.Skill s : ex.getSkills()) {
            ResumeSkill entity = new ResumeSkill();
            entity.setResumeId(resumeId);
            entity.setSkillName(s.getSkillName());
            entity.setLevel(s.getLevel());
            entity.setSortOrder(i++);
            skillMapper.insert(entity);
        }
    }

    public int computeCompleteness(Long resumeId) {
        int score = 0;
        ResumeBasic basic = basicMapper.selectById(resumeId);
        long edu = educationMapper.selectCount(new LambdaQueryWrapper<ResumeEducation>()
                .eq(ResumeEducation::getResumeId, resumeId));
        long exp = experienceMapper.selectCount(new LambdaQueryWrapper<ResumeExperience>()
                .eq(ResumeExperience::getResumeId, resumeId));
        long proj = projectMapper.selectCount(new LambdaQueryWrapper<ResumeProject>()
                .eq(ResumeProject::getResumeId, resumeId));
        long skill = skillMapper.selectCount(new LambdaQueryWrapper<ResumeSkill>()
                .eq(ResumeSkill::getResumeId, resumeId));

        if (edu > 0) {
            score += 15;
        }
        if (exp > 0) {
            score += 20;
        }
        if (proj > 0) {
            score += 25;
            boolean quantified = projectMapper.selectList(new LambdaQueryWrapper<ResumeProject>()
                            .eq(ResumeProject::getResumeId, resumeId))
                    .stream().anyMatch(p -> containsDigit(p.getDescription()) || containsDigit(p.getAchievements()));
            if (quantified) {
                score += 15;
            }
        }
        if (skill > 0) {
            score += 15;
        }
        if (basic != null
                && ((basic.getPhone() != null && !basic.getPhone().isBlank())
                || (basic.getEmail() != null && !basic.getEmail().isBlank()))) {
            score += 10;
        }
        return score;
    }

    private boolean containsDigit(String s) {
        if (s == null) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}