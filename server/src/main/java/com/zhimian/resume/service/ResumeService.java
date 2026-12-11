package com.zhimian.resume.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zhimian.common.BizException;
import com.zhimian.common.ConfigService;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.QuotaService;
import com.zhimian.resume.dto.ResumeDetailVO;
import com.zhimian.resume.dto.ResumeExtraction;
import com.zhimian.resume.dto.ResumeUpdateRequest;
import com.zhimian.resume.dto.ResumeVO;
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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;

@Service
public class ResumeService {

    private static final int MAX_RESUMES = 10;
    private static final String QUOTA_TYPE = "RESUME_PARSE";

    private final ResumeMapper resumeMapper;
    private final ResumeBasicMapper basicMapper;
    private final ResumeEducationMapper educationMapper;
    private final ResumeExperienceMapper experienceMapper;
    private final ResumeProjectMapper projectMapper;
    private final ResumeSkillMapper skillMapper;
    private final ResumeParseService parseService;
    private final QuotaService quotaService;
    private final ConfigService configService;
    private final JdbcTemplate jdbcTemplate;
    private final Executor taskExecutor;

    @Value("${zhimian.upload.dir}")
    private String uploadDir;

    @Value("${zhimian.upload.max-mb}")
    private int maxMb;

    public ResumeService(ResumeMapper resumeMapper,
                         ResumeBasicMapper basicMapper,
                         ResumeEducationMapper educationMapper,
                         ResumeExperienceMapper experienceMapper,
                         ResumeProjectMapper projectMapper,
                         ResumeSkillMapper skillMapper,
                         ResumeParseService parseService,
                         QuotaService quotaService,
                         ConfigService configService,
                         JdbcTemplate jdbcTemplate,
                         @Qualifier("taskExecutor") Executor taskExecutor) {
        this.resumeMapper = resumeMapper;
        this.basicMapper = basicMapper;
        this.educationMapper = educationMapper;
        this.experienceMapper = experienceMapper;
        this.projectMapper = projectMapper;
        this.skillMapper = skillMapper;
        this.parseService = parseService;
        this.quotaService = quotaService;
        this.configService = configService;
        this.jdbcTemplate = jdbcTemplate;
        this.taskExecutor = taskExecutor;
    }

    public List<ResumeVO> list(Long userId) {
        List<Resume> list = resumeMapper.selectList(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getUserId, userId)
                .isNull(Resume::getDeletedAt)
                .orderByDesc(Resume::getIsDefault)
                .orderByDesc(Resume::getUpdatedAt));
        List<ResumeVO> result = new ArrayList<>(list.size());
        for (Resume r : list) {
            result.add(ResumeVO.of(r));
        }
        return result;
    }

    @Transactional
    public ResumeVO upload(Long userId, MultipartFile file, String title) {
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = extensionOf(original);
        if (!"pdf".equals(ext) && !"docx".equals(ext)) {
            throw new BizException(ErrorCode.FILE_INVALID, "仅支持 PDF 或 DOCX 文件");
        }
        if (file.getSize() > (long) maxMb * 1024 * 1024) {
            throw new BizException(ErrorCode.FILE_INVALID, "文件不能超过 " + maxMb + "MB");
        }
        if (!magicMatches(file, ext)) {
            throw new BizException(ErrorCode.FILE_INVALID, "文件内容与扩展名不符");
        }

        long count = resumeMapper.selectCount(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getUserId, userId)
                .isNull(Resume::getDeletedAt));
        if (count >= MAX_RESUMES) {
            throw new BizException(ErrorCode.DUPLICATE, "最多 10 份简历");
        }

        int limit = configService.getInt("quota.resume_parse.daily", 5);
        quotaService.consume(userId, QUOTA_TYPE, limit);

        Path saved;
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().resolve(String.valueOf(userId));
            Files.createDirectories(dir);
            saved = dir.resolve(UUID.randomUUID().toString().replace("-", "") + "." + ext);
            file.transferTo(saved.toFile());
        } catch (Exception e) {
            throw new BizException(ErrorCode.SERVER_ERROR, "文件保存失败");
        }

        Resume resume = new Resume();
        resume.setUserId(userId);
        resume.setTitle(normalizeTitle(title, original));
        resume.setFileName(original);
        resume.setFilePath(saved.toString());
        resume.setFileSize((int) file.getSize());
        resume.setFileType(ext);
        resume.setParseStatus("PENDING");
        resume.setIsDefault(count == 0);
        resume.setCompletenessScore(0);
        resumeMapper.insert(resume);

        scheduleParse(resume.getId());

        Resume savedResume = resumeMapper.selectById(resume.getId());
        return ResumeVO.of(savedResume == null ? resume : savedResume);
    }

    public Map<String, Object> status(Long userId, Long id) {
        Resume r = requireOwned(userId, id);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("parseStatus", r.getParseStatus());
        m.put("parseError", r.getParseError());
        m.put("completenessScore", r.getCompletenessScore());
        return m;
    }

    public ResumeDetailVO detail(Long userId, Long id) {
        Resume r = requireOwned(userId, id);
        return ResumeDetailVO.of(r,
                basicMapper.selectById(id),
                educationMapper.selectList(new LambdaQueryWrapper<ResumeEducation>()
                        .eq(ResumeEducation::getResumeId, id).orderByAsc(ResumeEducation::getSortOrder)),
                experienceMapper.selectList(new LambdaQueryWrapper<ResumeExperience>()
                        .eq(ResumeExperience::getResumeId, id).orderByAsc(ResumeExperience::getSortOrder)),
                projectMapper.selectList(new LambdaQueryWrapper<ResumeProject>()
                        .eq(ResumeProject::getResumeId, id).orderByAsc(ResumeProject::getSortOrder)),
                skillMapper.selectList(new LambdaQueryWrapper<ResumeSkill>()
                        .eq(ResumeSkill::getResumeId, id).orderByAsc(ResumeSkill::getSortOrder)));
    }

    @Transactional
    public ResumeDetailVO update(Long userId, Long id, ResumeUpdateRequest req) {
        Resume r = requireOwned(userId, id);
        if ("PARSING".equals(r.getParseStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "解析中，暂不能编辑");
        }

        parseService.saveStructure(id, toExtraction(req));

        LambdaUpdateWrapper<Resume> uw = new LambdaUpdateWrapper<Resume>()
                .eq(Resume::getId, id)
                .set(Resume::getCompletenessScore, parseService.computeCompleteness(id));
        if (req.getTitle() != null && !req.getTitle().isBlank()) {
            uw.set(Resume::getTitle, req.getTitle().trim());
        }
        if ("FAILED".equals(r.getParseStatus())) {
            uw.set(Resume::getParseStatus, "SUCCESS").set(Resume::getParseError, null);
        }
        resumeMapper.update(null, uw);

        return detail(userId, id);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Resume r = requireOwned(userId, id);
        if ("PARSING".equals(r.getParseStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "解析中，暂不能删除");
        }
        Integer active = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM interview_session WHERE resume_id = ? AND status = 'IN_PROGRESS' AND deleted_at IS NULL",
                Integer.class, id);
        if (active != null && active > 0) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "该简历有进行中的面试，请先结束或删除面试");
        }

        resumeMapper.update(null, new LambdaUpdateWrapper<Resume>()
                .eq(Resume::getId, id)
                .set(Resume::getDeletedAt, LocalDateTime.now()));

        if (Boolean.TRUE.equals(r.getIsDefault())) {
            List<Resume> rest = resumeMapper.selectList(new LambdaQueryWrapper<Resume>()
                    .eq(Resume::getUserId, userId)
                    .isNull(Resume::getDeletedAt)
                    .orderByDesc(Resume::getUpdatedAt)
                    .last("LIMIT 1"));
            if (!rest.isEmpty()) {
                resumeMapper.update(null, new LambdaUpdateWrapper<Resume>()
                        .eq(Resume::getId, rest.get(0).getId())
                        .set(Resume::getIsDefault, true));
            }
        }
    }

    @Transactional
    public void setDefault(Long userId, Long id) {
        Resume r = requireOwned(userId, id);
        if (!"SUCCESS".equals(r.getParseStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "仅解析成功的简历可设为默认");
        }
        resumeMapper.update(null, new LambdaUpdateWrapper<Resume>()
                .eq(Resume::getUserId, userId)
                .isNull(Resume::getDeletedAt)
                .set(Resume::getIsDefault, false));
        resumeMapper.update(null, new LambdaUpdateWrapper<Resume>()
                .eq(Resume::getId, id)
                .set(Resume::getIsDefault, true));
    }

    @Transactional
    public void retryParse(Long userId, Long id) {
        Resume r = requireOwned(userId, id);
        if (!"FAILED".equals(r.getParseStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "仅解析失败的简历可重试");
        }
        int limit = configService.getInt("quota.resume_parse.daily", 5);
        quotaService.consume(userId, QUOTA_TYPE, limit);

        resumeMapper.update(null, new LambdaUpdateWrapper<Resume>()
                .eq(Resume::getId, id)
                .set(Resume::getParseStatus, "PENDING")
                .set(Resume::getParseError, null));
        scheduleParse(id);
    }

    /**
     * 事务提交后再投递解析任务，避免异步线程读不到未提交的记录。
     */
    private void scheduleParse(Long resumeId) {
        Runnable submit = () -> taskExecutor.execute(() -> parseService.parse(resumeId));
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    submit.run();
                }
            });
        } else {
            submit.run();
        }
    }

    private Resume requireOwned(Long userId, Long id) {
        Resume r = resumeMapper.selectById(id);
        if (r == null || r.getDeletedAt() != null || !r.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "简历不存在");
        }
        return r;
    }

    private String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
    }

    private boolean magicMatches(MultipartFile file, String ext) {
        try (var in = file.getInputStream()) {
            byte[] head = in.readNBytes(4);
            if (head.length < 4) {
                return false;
            }
            if ("pdf".equals(ext)) {
                return head[0] == 0x25 && head[1] == 0x50 && head[2] == 0x44 && head[3] == 0x46;
            }
            return head[0] == 0x50 && head[1] == 0x4B && head[2] == 0x03 && head[3] == 0x04;
        } catch (Exception e) {
            return false;
        }
    }

    private String normalizeTitle(String title, String original) {
        String t = (title == null || title.isBlank()) ? original : title;
        int dot = t.lastIndexOf('.');
        if (dot > 0) {
            t = t.substring(0, dot);
        }
        t = t.trim();
        return t.length() > 50 ? t.substring(0, 50) : t;
    }

    private ResumeExtraction toExtraction(ResumeUpdateRequest req) {
        ResumeExtraction ex = new ResumeExtraction();

        ResumeExtraction.Basic b = new ResumeExtraction.Basic();
        b.setFullName(req.getBasic().getFullName());
        b.setPhone(req.getBasic().getPhone());
        b.setEmail(req.getBasic().getEmail());
        b.setCity(req.getBasic().getCity());
        b.setYearsExp(req.getBasic().getYearsExp());
        b.setEducationLevel(req.getBasic().getEducationLevel());
        b.setJobIntention(req.getBasic().getJobIntention());
        b.setSelfEvaluation(req.getBasic().getSelfEvaluation());
        ex.setBasic(b);

        for (ResumeUpdateRequest.Education e : req.getEducations()) {
            ResumeExtraction.Education x = new ResumeExtraction.Education();
            x.setSchool(e.getSchool());
            x.setMajor(e.getMajor());
            x.setDegree(e.getDegree());
            x.setStartDate(e.getStartDate());
            x.setEndDate(e.getEndDate());
            x.setDescription(e.getDescription());
            ex.getEducations().add(x);
        }
        for (ResumeUpdateRequest.Experience e : req.getExperiences()) {
            ResumeExtraction.Experience x = new ResumeExtraction.Experience();
            x.setCompany(e.getCompany());
            x.setPosition(e.getPosition());
            x.setStartDate(e.getStartDate());
            x.setEndDate(e.getEndDate());
            x.setDescription(e.getDescription());
            x.setAchievements(e.getAchievements());
            ex.getExperiences().add(x);
        }
        for (ResumeUpdateRequest.Project p : req.getProjects()) {
            ResumeExtraction.Project x = new ResumeExtraction.Project();
            x.setProjectName(p.getProjectName());
            x.setRoleName(p.getRoleName());
            x.setStartDate(p.getStartDate());
            x.setEndDate(p.getEndDate());
            x.setDescription(p.getDescription());
            x.setTechStack(p.getTechStack());
            x.setAchievements(p.getAchievements());
            ex.getProjects().add(x);
        }
        for (ResumeUpdateRequest.Skill s : req.getSkills()) {
            ResumeExtraction.Skill x = new ResumeExtraction.Skill();
            x.setSkillName(s.getSkillName());
            x.setLevel(s.getLevel());
            ex.getSkills().add(x);
        }
        return ex;
    }
}