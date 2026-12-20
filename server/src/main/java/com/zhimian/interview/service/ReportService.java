package com.zhimian.interview.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.interview.dto.ReportAiResult;
import com.zhimian.interview.dto.ReportVO;
import com.zhimian.interview.entity.InterviewMessage;
import com.zhimian.interview.entity.InterviewQuestion;
import com.zhimian.interview.entity.InterviewReport;
import com.zhimian.interview.entity.InterviewSession;
import com.zhimian.interview.entity.ReportGrant;
import com.zhimian.interview.entity.ReportQuestionEval;
import com.zhimian.interview.mapper.InterviewMessageMapper;
import com.zhimian.interview.mapper.InterviewQuestionMapper;
import com.zhimian.interview.mapper.InterviewReportMapper;
import com.zhimian.interview.mapper.InterviewSessionMapper;
import com.zhimian.interview.mapper.ReportGrantMapper;
import com.zhimian.interview.mapper.ReportQuestionEvalMapper;
import com.zhimian.job.entity.Company;
import com.zhimian.job.entity.Job;
import com.zhimian.job.mapper.CompanyMapper;
import com.zhimian.job.mapper.JobMapper;
import com.zhimian.match.service.MatchPromptBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final InterviewReportMapper reportMapper;
    private final ReportQuestionEvalMapper evalMapper;
    private final ReportGrantMapper grantMapper;
    private final InterviewSessionMapper sessionMapper;
    private final InterviewQuestionMapper questionMapper;
    private final InterviewMessageMapper messageMapper;
    private final JobMapper jobMapper;
    private final CompanyMapper companyMapper;
    private final InterviewAiService aiService;
    private final MatchPromptBuilder promptBuilder;
    private final ObjectMapper objectMapper;
    private final Executor taskExecutor;
    private final JdbcTemplate jdbcTemplate;

    public ReportService(InterviewReportMapper reportMapper, ReportQuestionEvalMapper evalMapper,
                         ReportGrantMapper grantMapper, InterviewSessionMapper sessionMapper,
                         InterviewQuestionMapper questionMapper, InterviewMessageMapper messageMapper,
                         JobMapper jobMapper, CompanyMapper companyMapper,
                         InterviewAiService aiService, MatchPromptBuilder promptBuilder,
                         ObjectMapper objectMapper, @Qualifier("taskExecutor") Executor taskExecutor,
                         JdbcTemplate jdbcTemplate) {
        this.reportMapper = reportMapper;
        this.evalMapper = evalMapper;
        this.grantMapper = grantMapper;
        this.sessionMapper = sessionMapper;
        this.questionMapper = questionMapper;
        this.messageMapper = messageMapper;
        this.jobMapper = jobMapper;
        this.companyMapper = companyMapper;
        this.aiService = aiService;
        this.promptBuilder = promptBuilder;
        this.objectMapper = objectMapper;
        this.taskExecutor = taskExecutor;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 事务提交后再投递报告生成任务，避免异步线程读不到 GENERATING 状态。
     */
    public void submitGenerate(Long reportId) {
        Runnable submit = () -> taskExecutor.execute(() -> generate(reportId));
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

    public void generate(Long reportId) {
        InterviewReport report = reportMapper.selectById(reportId);
        if (report == null || !"GENERATING".equals(report.getStatus())) {
            return;
        }
        try {
            InterviewSession session = sessionMapper.selectById(report.getSessionId());
            if (session == null) {
                markFailed(reportId);
                return;
            }

            List<InterviewMessage> messages = messageMapper.selectList(
                    new LambdaQueryWrapper<InterviewMessage>()
                            .eq(InterviewMessage::getSessionId, session.getId())
                            .orderByAsc(InterviewMessage::getSeqNo));

            List<InterviewQuestion> questions = questionMapper.selectList(
                    new LambdaQueryWrapper<InterviewQuestion>()
                            .eq(InterviewQuestion::getSessionId, session.getId())
                            .orderByAsc(InterviewQuestion::getSeqNo));

            Map<Long, List<InterviewMessage>> byQuestion = messages.stream()
                    .filter(m -> m.getQuestionId() != null)
                    .collect(Collectors.groupingBy(InterviewMessage::getQuestionId));

            StringBuilder transcript = new StringBuilder();
            List<Integer> answeredSeqs = new ArrayList<>();
            for (InterviewQuestion q : questions) {
                List<InterviewMessage> qms = byQuestion.getOrDefault(q.getId(), List.of());
                boolean answered = qms.stream().anyMatch(m -> "CANDIDATE".equals(m.getSpeaker()));
                if (!answered) {
                    continue;
                }
                answeredSeqs.add(q.getSeqNo());
                transcript.append("【第").append(q.getSeqNo()).append("题】")
                        .append(q.getQuestionText()).append('\n');
                for (InterviewMessage m : qms) {
                    transcript.append("INTERVIEWER".equals(m.getSpeaker()) ? "面试官：" : "候选人：")
                            .append(m.getContent()).append('\n');
                }
            }

            String jobTitle = "自定义岗位";
            String jd = session.getJdText() == null ? "" : session.getJdText();
            if (session.getJobId() != null) {
                Job job = jobMapper.selectById(session.getJobId());
                if (job != null) {
                    jobTitle = job.getTitle();
                    if (jd.isBlank()) {
                        jd = job.getDescription();
                    }
                }
            }
            String resumeSummary = promptBuilder.buildResumeSummary(session.getResumeId());

            ReportAiResult ai = aiService.report(jobTitle, jd, resumeSummary,
                    transcript.toString(), answeredSeqs);

            int pro = clamp(ai.getDimensions().getProfessional());
            int expr = clamp(ai.getDimensions().getExpression());
            int proj = clamp(ai.getDimensions().getProject());
            int match = clamp(ai.getDimensions().getMatch());
            int adapt = clamp(ai.getDimensions().getAdaptability());
            int overall = (int) Math.round(pro * 0.30 + expr * 0.20 + proj * 0.20
                    + match * 0.20 + adapt * 0.10);

            reportMapper.update(null, new LambdaUpdateWrapper<InterviewReport>()
                    .eq(InterviewReport::getId, reportId)
                    .set(InterviewReport::getDimProfessional, pro)
                    .set(InterviewReport::getDimExpression, expr)
                    .set(InterviewReport::getDimProject, proj)
                    .set(InterviewReport::getDimMatch, match)
                    .set(InterviewReport::getDimAdaptability, adapt)
                    .set(InterviewReport::getOverallScore, overall)
                    .set(InterviewReport::getGrade, grade(overall))
                    .set(InterviewReport::getSummary, ai.getSummary())
                    .set(InterviewReport::getImprovementJson, toJson(ai.getImprovements()))
                    .set(InterviewReport::getRecommendJson, toJson(ai.getRecommendations()))
                    .set(InterviewReport::getStatus, "SUCCESS"));

            saveQuestionEvals(reportId, session.getId(), ai.getQuestions(), answeredSeqs);

            try {
                jdbcTemplate.update(
                        "INSERT INTO sys_notification(user_id, type, title, content, biz_type, biz_id) "
                                + "VALUES(?,?,?,?,?,?)",
                        session.getSeekerId(), "REPORT_DONE", "报告生成完成",
                        "你的模拟面试报告已生成，点击查看", "REPORT", reportId);
            } catch (Exception ignored) {
            }
        } catch (Exception e) {
            log.warn("报告生成失败 reportId={}: {}", reportId, e.getMessage());
            markFailed(reportId);
        }
    }

    private void saveQuestionEvals(Long reportId, Long sessionId,
                                   List<ReportAiResult.QuestionEval> evals,
                                   List<Integer> answeredSeqs) {
        evalMapper.delete(new LambdaQueryWrapper<ReportQuestionEval>()
                .eq(ReportQuestionEval::getReportId, reportId));

        Map<Integer, InterviewQuestion> bySeq = questionMapper.selectList(
                        new LambdaQueryWrapper<InterviewQuestion>()
                                .eq(InterviewQuestion::getSessionId, sessionId))
                .stream().collect(Collectors.toMap(InterviewQuestion::getSeqNo, q -> q, (a, b) -> a));

        for (ReportAiResult.QuestionEval e : evals) {
            if (e.getSeqNo() == null || !answeredSeqs.contains(e.getSeqNo())) {
                continue;
            }
            InterviewQuestion q = bySeq.get(e.getSeqNo());
            if (q == null) {
                continue;
            }
            ReportQuestionEval entity = new ReportQuestionEval();
            entity.setReportId(reportId);
            entity.setQuestionId(q.getId());
            entity.setScore(clamp(e.getScore()));
            entity.setHighlights(e.getHighlights());
            entity.setIssues(e.getIssues());
            entity.setReferencePoints(e.getReferencePoints());
            evalMapper.insert(entity);
        }
    }

    public ReportVO get(Long userId, Long reportId) {
        InterviewReport report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "报告不存在");
        }
        InterviewSession session = sessionMapper.selectById(report.getSessionId());
        if (session == null || session.getDeletedAt() != null
                || !session.getSeekerId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "报告不存在");
        }
        return toVO(report);
    }

    @Transactional
    public void retry(Long userId, Long reportId) {
        InterviewReport report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "报告不存在");
        }
        InterviewSession session = sessionMapper.selectById(report.getSessionId());
        if (session == null || session.getDeletedAt() != null
                || !session.getSeekerId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "报告不存在");
        }
        if (!"FAILED".equals(report.getStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "只有失败的报告可以重试");
        }
        reportMapper.update(null, new LambdaUpdateWrapper<InterviewReport>()
                .eq(InterviewReport::getId, reportId)
                .set(InterviewReport::getStatus, "GENERATING"));
        submitGenerate(reportId);
    }

    public List<ReportVO.GrantVO> listGrants(Long reportId) {
        List<ReportGrant> grants = grantMapper.selectList(new LambdaQueryWrapper<ReportGrant>()
                .eq(ReportGrant::getReportId, reportId)
                .orderByDesc(ReportGrant::getGrantedAt));
        List<ReportVO.GrantVO> result = new ArrayList<>();
        for (ReportGrant g : grants) {
            result.add(toGrantVO(g));
        }
        return result;
    }

    @Transactional
    public List<ReportVO.GrantVO> addGrants(Long userId, Long reportId, List<Long> companyIds) {
        InterviewReport report = requireOwnedReport(userId, reportId);
        if (companyIds == null || companyIds.isEmpty() || companyIds.size() > 20) {
            throw new BizException(ErrorCode.PARAM_ERROR, "请选择 1-20 个企业");
        }
        for (Long companyId : companyIds) {
            Company c = companyMapper.selectById(companyId);
            if (c == null || c.getDeletedAt() != null || !"APPROVED".equals(c.getAuditStatus())) {
                throw new BizException(ErrorCode.NOT_FOUND, "企业不存在或未通过审核");
            }
            ReportGrant existing = grantMapper.selectOne(new LambdaQueryWrapper<ReportGrant>()
                    .eq(ReportGrant::getReportId, report.getId())
                    .eq(ReportGrant::getCompanyId, companyId));
            if (existing == null) {
                ReportGrant g = new ReportGrant();
                g.setReportId(report.getId());
                g.setSeekerId(userId);
                g.setCompanyId(companyId);
                g.setStatus("ACTIVE");
                grantMapper.insert(g);
            } else if (!"ACTIVE".equals(existing.getStatus())) {
                grantMapper.update(null, new LambdaUpdateWrapper<ReportGrant>()
                        .eq(ReportGrant::getId, existing.getId())
                        .set(ReportGrant::getStatus, "ACTIVE")
                        .set(ReportGrant::getRevokedAt, null));
            }
        }
        return listGrants(reportId);
    }

    @Transactional
    public List<ReportVO.GrantVO> removeGrant(Long userId, Long reportId, Long companyId) {
        InterviewReport report = requireOwnedReport(userId, reportId);
        grantMapper.update(null, new LambdaUpdateWrapper<ReportGrant>()
                .eq(ReportGrant::getReportId, report.getId())
                .eq(ReportGrant::getCompanyId, companyId)
                .set(ReportGrant::getStatus, "REVOKED")
                .set(ReportGrant::getRevokedAt, java.time.LocalDateTime.now()));
        return listGrants(reportId);
    }

    @Transactional
    public void revokeAllGrantsForSession(Long sessionId) {
        List<InterviewReport> reports = reportMapper.selectList(new LambdaQueryWrapper<InterviewReport>()
                .eq(InterviewReport::getSessionId, sessionId));
        for (InterviewReport r : reports) {
            grantMapper.update(null, new LambdaUpdateWrapper<ReportGrant>()
                    .eq(ReportGrant::getReportId, r.getId())
                    .set(ReportGrant::getStatus, "REVOKED"));
        }
    }

    public List<Map<String, Object>> visibleCompanies() {
        return companyMapper.selectList(new LambdaQueryWrapper<Company>()
                        .eq(Company::getAuditStatus, "APPROVED")
                        .isNull(Company::getDeletedAt))
                .stream().map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", c.getId());
                    m.put("name", c.getName());
                    m.put("industry", c.getIndustry());
                    m.put("city", c.getCity());
                    return m;
                }).collect(Collectors.toList());
    }

    private InterviewReport requireOwnedReport(Long userId, Long reportId) {
        InterviewReport report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "报告不存在");
        }
        InterviewSession session = sessionMapper.selectById(report.getSessionId());
        if (session == null || session.getDeletedAt() != null
                || !session.getSeekerId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "报告不存在");
        }
        return report;
    }

    private ReportVO toVO(InterviewReport report) {
        ReportVO vo = new ReportVO();
        vo.setId(report.getId());
        vo.setSessionId(report.getSessionId());
        vo.setStatus(report.getStatus());
        vo.setOverallScore(report.getOverallScore());
        vo.setGrade(report.getGrade());
        vo.setSummary(report.getSummary());
        vo.setCreatedAt(report.getCreatedAt());
        vo.setGrants(listGrants(report.getId()));

        if ("SUCCESS".equals(report.getStatus())) {
            Map<String, Integer> dims = new LinkedHashMap<>();
            dims.put("professional", report.getDimProfessional());
            dims.put("expression", report.getDimExpression());
            dims.put("project", report.getDimProject());
            dims.put("match", report.getDimMatch());
            dims.put("adaptability", report.getDimAdaptability());
            vo.setDimensions(dims);

            vo.setImprovements(readJson(report.getImprovementJson(),
                    new TypeReference<List<Map<String, String>>>() {
                    }));
            vo.setRecommendations(readJson(report.getRecommendJson(),
                    new TypeReference<List<String>>() {
                    }));
            vo.setQuestions(loadQuestionEvals(report));
        }
        return vo;
    }

    private List<ReportVO.QuestionEvalVO> loadQuestionEvals(InterviewReport report) {
        List<ReportQuestionEval> evals = evalMapper.selectList(new LambdaQueryWrapper<ReportQuestionEval>()
                .eq(ReportQuestionEval::getReportId, report.getId()));
        Map<Long, InterviewQuestion> questions = new HashMap<>();
        for (InterviewQuestion q : questionMapper.selectList(new LambdaQueryWrapper<InterviewQuestion>()
                .eq(InterviewQuestion::getSessionId, report.getSessionId()))) {
            questions.put(q.getId(), q);
        }
        List<ReportVO.QuestionEvalVO> result = new ArrayList<>();
        for (ReportQuestionEval e : evals) {
            InterviewQuestion q = questions.get(e.getQuestionId());
            ReportVO.QuestionEvalVO vo = new ReportVO.QuestionEvalVO();
            vo.setQuestionId(e.getQuestionId());
            vo.setSeqNo(q == null ? null : q.getSeqNo());
            vo.setQuestionText(q == null ? null : q.getQuestionText());
            vo.setScore(e.getScore());
            vo.setHighlights(e.getHighlights());
            vo.setIssues(e.getIssues());
            vo.setReferencePoints(e.getReferencePoints());
            result.add(vo);
        }
        result.sort((a, b) -> {
            int sa = a.getSeqNo() == null ? 0 : a.getSeqNo();
            int sb = b.getSeqNo() == null ? 0 : b.getSeqNo();
            return Integer.compare(sa, sb);
        });
        return result;
    }

    private ReportVO.GrantVO toGrantVO(ReportGrant g) {
        ReportVO.GrantVO vo = new ReportVO.GrantVO();
        vo.setCompanyId(g.getCompanyId());
        Company c = companyMapper.selectById(g.getCompanyId());
        vo.setCompanyName(c == null ? null : c.getName());
        vo.setStatus(g.getStatus());
        vo.setGrantedAt(g.getGrantedAt());
        return vo;
    }

    private void markFailed(Long reportId) {
        reportMapper.update(null, new LambdaUpdateWrapper<InterviewReport>()
                .eq(InterviewReport::getId, reportId)
                .set(InterviewReport::getStatus, "FAILED"));
    }

    private String toJson(Object o) {
        try {
            return objectMapper.writeValueAsString(o);
        } catch (Exception e) {
            return "[]";
        }
    }

    private <T> T readJson(String json, TypeReference<T> type) {
        try {
            return json == null ? objectMapper.readValue("[]", type) : objectMapper.readValue(json, type);
        } catch (Exception e) {
            try {
                return objectMapper.readValue("[]", type);
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    private int clamp(Integer v) {
        if (v == null) {
            return 0;
        }
        return Math.max(0, Math.min(100, v));
    }

    private String grade(int score) {
        if (score >= 85) {
            return "优秀";
        }
        if (score >= 70) {
            return "良好";
        }
        if (score >= 60) {
            return "合格";
        }
        return "待提升";
    }
}