package com.zhimian.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhimian.admin.dto.CandidateDetailVO;
import com.zhimian.admin.dto.CandidateSummaryVO;
import com.zhimian.admin.support.AdminAuth;
import com.zhimian.admin.support.AuditLogger;
import com.zhimian.common.BizException;
import com.zhimian.common.ConfigService;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.PageVO;
import com.zhimian.common.QuotaService;
import com.zhimian.job.service.RuleMatchService;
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
import com.zhimian.user.entity.SeekerPrivacy;
import com.zhimian.user.entity.SeekerProfile;
import com.zhimian.user.mapper.SeekerPrivacyMapper;
import com.zhimian.user.mapper.SeekerProfileMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminTalentService {

    private final AdminAuth adminAuth;
    private final JdbcTemplate jdbcTemplate;
    private final RuleMatchService ruleMatchService;
    private final ResumeMapper resumeMapper;
    private final ResumeBasicMapper basicMapper;
    private final ResumeEducationMapper educationMapper;
    private final ResumeExperienceMapper experienceMapper;
    private final ResumeProjectMapper projectMapper;
    private final ResumeSkillMapper skillMapper;
    private final SeekerProfileMapper profileMapper;
    private final SeekerPrivacyMapper privacyMapper;
    private final AuditLogger auditLogger;
    private final QuotaService quotaService;
    private final ConfigService configService;

    public AdminTalentService(AdminAuth adminAuth, JdbcTemplate jdbcTemplate,
                              RuleMatchService ruleMatchService, ResumeMapper resumeMapper,
                              ResumeBasicMapper basicMapper, ResumeEducationMapper educationMapper,
                              ResumeExperienceMapper experienceMapper, ResumeProjectMapper projectMapper,
                              ResumeSkillMapper skillMapper, SeekerProfileMapper profileMapper,
                              SeekerPrivacyMapper privacyMapper, AuditLogger auditLogger,
                              QuotaService quotaService, ConfigService configService) {
        this.adminAuth = adminAuth;
        this.jdbcTemplate = jdbcTemplate;
        this.ruleMatchService = ruleMatchService;
        this.resumeMapper = resumeMapper;
        this.basicMapper = basicMapper;
        this.educationMapper = educationMapper;
        this.experienceMapper = experienceMapper;
        this.projectMapper = projectMapper;
        this.skillMapper = skillMapper;
        this.profileMapper = profileMapper;
        this.privacyMapper = privacyMapper;
        this.auditLogger = auditLogger;
        this.quotaService = quotaService;
        this.configService = configService;
    }

    public PageVO<CandidateSummaryVO> list(String targetPosition, BigDecimal yearsExpMin,
                                           BigDecimal yearsExpMax, String educationLevels,
                                           String skills, Integer matchMin, Integer matchMax,
                                           String keyword, Boolean onlyApplied, Long jobId,
                                           String sort, int pageNo, int size) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        Long companyId = ctx.companyId();

        StringBuilder sql = new StringBuilder("""
                SELECT p.user_id, p.target_position, p.years_exp, p.education_level, p.city,
                       r.id AS resume_id, r.completeness_score, b.full_name, u.last_login_at
                FROM seeker_profile p
                JOIN seeker_privacy pv ON pv.user_id = p.user_id
                JOIN sys_user u ON u.id = p.user_id AND u.status='ACTIVE' AND u.deleted_at IS NULL
                JOIN resume r ON r.id = (
                    SELECT r2.id FROM resume r2
                    WHERE r2.user_id = p.user_id AND r2.deleted_at IS NULL AND r2.parse_status='SUCCESS'
                    ORDER BY r2.is_default DESC, r2.updated_at DESC LIMIT 1)
                LEFT JOIN resume_basic b ON b.resume_id = r.id
                WHERE pv.resume_public = 1
                """);
        List<Object> args = new ArrayList<>();

        if (targetPosition != null && !targetPosition.isBlank()) {
            List<String> vals = split(targetPosition);
            sql.append(" AND p.target_position IN (").append(placeholders(vals.size())).append(")");
            args.addAll(vals);
        }
        if (yearsExpMin != null) {
            sql.append(" AND p.years_exp >= ?");
            args.add(yearsExpMin);
        }
        if (yearsExpMax != null) {
            sql.append(" AND p.years_exp <= ?");
            args.add(yearsExpMax);
        }
        if (educationLevels != null && !educationLevels.isBlank()) {
            List<String> vals = split(educationLevels);
            sql.append(" AND p.education_level IN (").append(placeholders(vals.size())).append(")");
            args.addAll(vals);
        }
        if (skills != null && !skills.isBlank()) {
            List<String> vals = split(skills);
            sql.append(" AND EXISTS (SELECT 1 FROM resume_skill rs WHERE rs.resume_id = r.id AND rs.skill_name IN (")
                    .append(placeholders(vals.size())).append("))");
            args.addAll(vals);
        }
        if (keyword != null && !keyword.isBlank()) {
            String kw = "%" + keyword.trim() + "%";
            sql.append(" AND (b.full_name LIKE ? OR EXISTS (SELECT 1 FROM resume_skill rs2 ")
                    .append("WHERE rs2.resume_id = r.id AND rs2.skill_name LIKE ?) ")
                    .append("OR EXISTS (SELECT 1 FROM resume_project rp WHERE rp.resume_id = r.id AND rp.project_name LIKE ?))");
            args.add(kw);
            args.add(kw);
            args.add(kw);
        }
        if (Boolean.TRUE.equals(onlyApplied)) {
            sql.append(" AND EXISTS (SELECT 1 FROM job_application a JOIN job j ON j.id=a.job_id ")
                    .append("WHERE a.seeker_id = p.user_id AND j.company_id = ? AND a.status <> 'WITHDRAWN')");
            args.add(companyId);
        }

        List<Row> rows = jdbcTemplate.query(sql.toString(), (rs, i) -> new Row(
                rs.getLong("user_id"),
                rs.getString("target_position"),
                rs.getBigDecimal("years_exp"),
                rs.getString("education_level"),
                rs.getString("city"),
                rs.getLong("resume_id"),
                (Integer) rs.getObject("completeness_score"),
                rs.getString("full_name"),
                toLocal(rs.getTimestamp("last_login_at"))), args.toArray());

        if (rows.isEmpty()) {
            return PageVO.of(List.of(), 0, pageNo, size);
        }

        List<Long> resumeIds = rows.stream().map(Row::resumeId).toList();
        List<Long> seekerIds = rows.stream().map(Row::seekerId).toList();

        Map<Long, List<String>> skillMap = new HashMap<>();
        for (ResumeSkill s : skillMapper.selectList(new LambdaQueryWrapper<ResumeSkill>()
                .in(ResumeSkill::getResumeId, resumeIds))) {
            skillMap.computeIfAbsent(s.getResumeId(), k -> new ArrayList<>()).add(s.getSkillName());
        }

        Set<Long> appliedSeekers = jdbcTemplate.query(
                "SELECT DISTINCT a.seeker_id FROM job_application a JOIN job j ON j.id=a.job_id "
                        + "WHERE j.company_id=? AND a.status <> 'WITHDRAWN' AND a.seeker_id IN ("
                        + placeholders(seekerIds.size()) + ")",
                (rs, i) -> rs.getLong(1), concat(new Object[]{companyId}, seekerIds.toArray()))
                .stream().collect(Collectors.toSet());

        List<CandidateSummaryVO> list = new ArrayList<>();
        for (Row row : rows) {
            CandidateSummaryVO vo = new CandidateSummaryVO();
            vo.setSeekerId(row.seekerId());
            vo.setName(maskName(row.fullName()));
            vo.setTargetPosition(row.targetPosition());
            vo.setYearsExp(row.yearsExp());
            vo.setEducationLevel(row.educationLevel());
            vo.setCity(row.city());
            List<String> skillsOfResume = skillMap.getOrDefault(row.resumeId(), List.of());
            vo.setSkills(skillsOfResume.size() > 10 ? skillsOfResume.subList(0, 10) : skillsOfResume);
            vo.setCompletenessScore(row.completenessScore() == null ? 0 : row.completenessScore());
            vo.setLastActiveAt(row.lastActiveAt());
            vo.setApplied(appliedSeekers.contains(row.seekerId()));
            if (jobId != null) {
                RuleMatchService.Detail d = ruleMatchService.detail(jobId, row.resumeId());
                vo.setMatchScore(d == null ? null : d.total());
            }
            list.add(vo);
        }

        if (matchMin != null || matchMax != null) {
            list.removeIf(v -> {
                Integer s = v.getMatchScore();
                if (s == null) {
                    return true;
                }
                return (matchMin != null && s < matchMin) || (matchMax != null && s > matchMax);
            });
        }

        if ("active".equals(sort)) {
            list.sort((a, b) -> compareDesc(a.getLastActiveAt(), b.getLastActiveAt()));
        } else if ("complete".equals(sort)) {
            list.sort((a, b) -> Integer.compare(
                    b.getCompletenessScore() == null ? 0 : b.getCompletenessScore(),
                    a.getCompletenessScore() == null ? 0 : a.getCompletenessScore()));
        } else if (jobId != null) {
            list.sort((a, b) -> Integer.compare(
                    b.getMatchScore() == null ? -1 : b.getMatchScore(),
                    a.getMatchScore() == null ? -1 : a.getMatchScore()));
        } else {
            list.sort((a, b) -> compareDesc(a.getLastActiveAt(), b.getLastActiveAt()));
        }

        int total = list.size();
        int from = Math.min((pageNo - 1) * size, total);
        int to = Math.min(from + size, total);
        return PageVO.of(new ArrayList<>(list.subList(from, to)), total, pageNo, size);
    }

    public CandidateDetailVO detail(Long seekerId, Long jobId) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        Long companyId = ctx.companyId();

        SeekerProfile profile = profileMapper.selectById(seekerId);
        if (profile == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "候选人不存在");
        }
        SeekerPrivacy privacy = privacyMapper.selectById(seekerId);
        if (privacy == null || !Boolean.TRUE.equals(privacy.getResumePublic())) {
            throw new BizException(ErrorCode.NOT_FOUND, "候选人未公开简历");
        }

        Resume resume = resumeMapper.selectOne(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getUserId, seekerId)
                .isNull(Resume::getDeletedAt)
                .eq(Resume::getParseStatus, "SUCCESS")
                .orderByDesc(Resume::getIsDefault)
                .orderByDesc(Resume::getUpdatedAt)
                .last("LIMIT 1"));
        if (resume == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "候选人暂无可用简历");
        }

        // 招聘方每日查看候选人详情配额（默认 50）
        int viewLimit = configService.getInt("quota.job_view.daily", 50);
        quotaService.consume(ctx.userId(), "JOB_VIEW", viewLimit);

        ResumeBasic basic = basicMapper.selectById(resume.getId());
        boolean contactUnlocked = isContactUnlocked(companyId, seekerId, privacy);

        CandidateDetailVO vo = new CandidateDetailVO();
        vo.setSeekerId(seekerId);
        vo.setName(maskName(basic == null ? null : basic.getFullName()));
        vo.setTargetPosition(profile.getTargetPosition());
        vo.setYearsExp(profile.getYearsExp());
        vo.setEducationLevel(profile.getEducationLevel());
        vo.setCity(profile.getCity());
        if (contactUnlocked) {
            vo.setPhone(basic == null ? null : basic.getPhone());
            vo.setEmail(basic == null ? null : basic.getEmail());
        } else {
            vo.setPhone(maskPhone(basic == null ? null : basic.getPhone()));
            vo.setEmail(maskEmail(basic == null ? null : basic.getEmail()));
        }
        vo.setContactUnlocked(contactUnlocked);
        vo.setResumePublic(true);

        CandidateDetailVO.ResumeView view = new CandidateDetailVO.ResumeView();
        view.setBasic(basic);
        view.setEducations(educationMapper.selectList(new LambdaQueryWrapper<ResumeEducation>()
                .eq(ResumeEducation::getResumeId, resume.getId()).orderByAsc(ResumeEducation::getSortOrder)));
        view.setExperiences(experienceMapper.selectList(new LambdaQueryWrapper<ResumeExperience>()
                .eq(ResumeExperience::getResumeId, resume.getId()).orderByAsc(ResumeExperience::getSortOrder)));
        view.setProjects(projectMapper.selectList(new LambdaQueryWrapper<ResumeProject>()
                .eq(ResumeProject::getResumeId, resume.getId()).orderByAsc(ResumeProject::getSortOrder)));
        view.setSkills(skillMapper.selectList(new LambdaQueryWrapper<ResumeSkill>()
                .eq(ResumeSkill::getResumeId, resume.getId()).orderByAsc(ResumeSkill::getSortOrder)));
        vo.setResume(view);

        if (jobId != null) {
            RuleMatchService.Detail d = ruleMatchService.detail(jobId, resume.getId());
            if (d != null) {
                CandidateDetailVO.RuleMatch rm = new CandidateDetailVO.RuleMatch();
                rm.setTotalScore(d.total());
                Map<String, Integer> dims = new LinkedHashMap<>();
                dims.put("skill", d.skill());
                dims.put("experience", d.experience());
                dims.put("education", d.education());
                rm.setDimensions(dims);
                rm.setHits(d.hits());
                rm.setGaps(d.gaps());
                vo.setRuleMatch(rm);
            }
        }

        vo.setReportSummary(reportSummary(companyId, seekerId));

        auditLogger.access(ctx.userId(), "RECRUITER", seekerId, "RESUME", resume.getId(),
                contactUnlocked ? "含明文联系方式" : "脱敏信息");

        return vo;
    }

    public CandidateDetailVO.RuleMatch match(Long seekerId, Long jobId) {
        adminAuth.requireRecruiter();
        com.zhimian.resume.entity.Resume resume = resumeMapper.selectOne(
                new LambdaQueryWrapper<com.zhimian.resume.entity.Resume>()
                        .eq(com.zhimian.resume.entity.Resume::getUserId, seekerId)
                        .isNull(com.zhimian.resume.entity.Resume::getDeletedAt)
                        .eq(com.zhimian.resume.entity.Resume::getParseStatus, "SUCCESS")
                        .orderByDesc(com.zhimian.resume.entity.Resume::getIsDefault)
                        .orderByDesc(com.zhimian.resume.entity.Resume::getUpdatedAt)
                        .last("LIMIT 1"));
        if (resume == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "候选人暂无可用简历");
        }
        RuleMatchService.Detail d = ruleMatchService.detail(jobId, resume.getId());
        if (d == null) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "该职位未设置技能要求，无法做规则匹配");
        }
        CandidateDetailVO.RuleMatch rm = new CandidateDetailVO.RuleMatch();
        rm.setTotalScore(d.total());
        Map<String, Integer> dims = new LinkedHashMap<>();
        dims.put("skill", d.skill());
        dims.put("experience", d.experience());
        dims.put("education", d.education());
        rm.setDimensions(dims);
        rm.setHits(d.hits());
        rm.setGaps(d.gaps());
        return rm;
    }

    private CandidateDetailVO.ReportSummary reportSummary(Long companyId, Long seekerId) {
        List<CandidateDetailVO.ReportSummary> list = jdbcTemplate.query("""
                        SELECT r.id, r.overall_score, r.grade, r.dim_professional, r.dim_expression,
                               r.dim_project, r.dim_match, r.dim_adaptability
                        FROM report_grant g
                        JOIN interview_report r ON r.id = g.report_id
                        JOIN interview_session s ON s.id = r.session_id
                        WHERE g.seeker_id = ? AND g.company_id = ? AND g.status = 'ACTIVE'
                          AND s.deleted_at IS NULL AND r.status = 'SUCCESS'
                        ORDER BY r.created_at DESC LIMIT 1
                        """,
                (rs, i) -> {
                    CandidateDetailVO.ReportSummary rs2 = new CandidateDetailVO.ReportSummary();
                    rs2.setReportId(rs.getLong("id"));
                    rs2.setOverallScore((Integer) rs.getObject("overall_score"));
                    rs2.setGrade(rs.getString("grade"));
                    Map<String, Integer> dims = new LinkedHashMap<>();
                    dims.put("professional", (Integer) rs.getObject("dim_professional"));
                    dims.put("expression", (Integer) rs.getObject("dim_expression"));
                    dims.put("project", (Integer) rs.getObject("dim_project"));
                    dims.put("match", (Integer) rs.getObject("dim_match"));
                    dims.put("adaptability", (Integer) rs.getObject("dim_adaptability"));
                    rs2.setDimensions(dims);
                    return rs2;
                }, seekerId, companyId);
        return list.isEmpty() ? null : list.get(0);
    }

    private boolean isContactUnlocked(Long companyId, Long seekerId, SeekerPrivacy privacy) {
        if (!Boolean.TRUE.equals(privacy.getAllowContactView())) {
            return false;
        }
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM invitation WHERE company_id=? AND seeker_id=? AND status='ACCEPTED'",
                Long.class, companyId, seekerId);
        return count != null && count > 0;
    }

    private record Row(Long seekerId, String targetPosition, BigDecimal yearsExp,
                       String educationLevel, String city, Long resumeId,
                       Integer completenessScore, String fullName, LocalDateTime lastActiveAt) {
    }

    private List<String> split(String s) {
        List<String> list = new ArrayList<>();
        for (String p : s.split(",")) {
            if (!p.isBlank()) {
                list.add(p.trim());
            }
        }
        return list;
    }

    private String placeholders(int n) {
        return String.join(",", java.util.Collections.nCopies(n, "?"));
    }

    private Object[] concat(Object[] first, Object[] second) {
        Object[] all = new Object[first.length + second.length];
        System.arraycopy(first, 0, all, 0, first.length);
        System.arraycopy(second, 0, all, first.length, second.length);
        return all;
    }

    private int compareDesc(LocalDateTime a, LocalDateTime b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return 1;
        }
        if (b == null) {
            return -1;
        }
        return b.compareTo(a);
    }

    private LocalDateTime toLocal(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private String maskName(String name) {
        if (name == null || name.isBlank()) {
            return "匿名";
        }
        return name.charAt(0) + "*";
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    private String maskEmail(String email) {
        if (email == null) {
            return null;
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return email;
        }
        return email.charAt(0) + "***" + email.substring(at);
    }
}