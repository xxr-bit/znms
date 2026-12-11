package com.zhimian.interview.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zhimian.common.BizException;
import com.zhimian.common.ConfigService;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.QuotaService;
import com.zhimian.interview.dto.CreateInterviewRequest;
import com.zhimian.interview.dto.InterviewSessionVO;
import com.zhimian.interview.dto.MessagesVO;
import com.zhimian.interview.dto.QuestionPlan;
import com.zhimian.interview.dto.TurnResult;
import com.zhimian.interview.entity.InterviewMessage;
import com.zhimian.interview.entity.InterviewQuestion;
import com.zhimian.interview.entity.InterviewReport;
import com.zhimian.interview.entity.InterviewSession;
import com.zhimian.interview.mapper.InterviewMessageMapper;
import com.zhimian.interview.mapper.InterviewQuestionMapper;
import com.zhimian.interview.mapper.InterviewReportMapper;
import com.zhimian.interview.mapper.InterviewSessionMapper;
import com.zhimian.job.entity.Job;
import com.zhimian.job.mapper.JobMapper;
import com.zhimian.match.service.MatchPromptBuilder;
import com.zhimian.resume.entity.Resume;
import com.zhimian.resume.mapper.ResumeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class InterviewService {

    private final InterviewSessionMapper sessionMapper;
    private final InterviewQuestionMapper questionMapper;
    private final InterviewMessageMapper messageMapper;
    private final InterviewReportMapper reportMapper;
    private final ResumeMapper resumeMapper;
    private final JobMapper jobMapper;
    private final QuotaService quotaService;
    private final ConfigService configService;
    private final InterviewAiService aiService;
    private final MatchPromptBuilder promptBuilder;
    private final ReportService reportService;

    public InterviewService(InterviewSessionMapper sessionMapper, InterviewQuestionMapper questionMapper,
                            InterviewMessageMapper messageMapper, InterviewReportMapper reportMapper,
                            ResumeMapper resumeMapper, JobMapper jobMapper, QuotaService quotaService,
                            ConfigService configService, InterviewAiService aiService,
                            MatchPromptBuilder promptBuilder, ReportService reportService) {
        this.sessionMapper = sessionMapper;
        this.questionMapper = questionMapper;
        this.messageMapper = messageMapper;
        this.reportMapper = reportMapper;
        this.resumeMapper = resumeMapper;
        this.jobMapper = jobMapper;
        this.quotaService = quotaService;
        this.configService = configService;
        this.aiService = aiService;
        this.promptBuilder = promptBuilder;
        this.reportService = reportService;
    }

    @Transactional
    public InterviewSessionVO create(Long userId, CreateInterviewRequest req) {
        Resume resume = resumeMapper.selectById(req.getResumeId());
        if (resume == null || resume.getDeletedAt() != null || !resume.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "简历不存在");
        }
        if (!"SUCCESS".equals(resume.getParseStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "简历尚未解析成功，暂不能开始面试");
        }

        Job job = null;
        String jdText = req.getJdText();
        String jobTitle = "自定义岗位";
        if (req.getJobId() != null) {
            job = jobMapper.selectById(req.getJobId());
            if (job == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "职位不存在");
            }
            jobTitle = job.getTitle();
            if (jdText == null || jdText.isBlank()) {
                jdText = job.getDescription();
            }
        }
        if (jdText == null || jdText.isBlank()) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "请提供职位或 JD 内容");
        }
        if (jdText.length() > 5000) {
            jdText = jdText.substring(0, 5000);
        }
        if (req.getQuestionCount() != 5 && req.getQuestionCount() != 8 && req.getQuestionCount() != 10) {
            throw new BizException(ErrorCode.PARAM_ERROR, "题数只能是 5、8、10");
        }

        int limit = configService.getInt("quota.interview.daily", 2);
        quotaService.consume(userId, "INTERVIEW", limit);

        InterviewSession session = new InterviewSession();
        session.setSeekerId(userId);
        session.setResumeId(req.getResumeId());
        session.setJobId(req.getJobId());
        session.setJdText(jdText.length() > 2000 ? jdText.substring(0, 2000) : jdText);
        session.setInterviewType(req.getInterviewType());
        session.setDifficulty(req.getDifficulty());
        session.setQuestionCount(req.getQuestionCount());
        session.setStatus("IN_PROGRESS");
        session.setCurrentSeq(1);
        session.setStartedAt(LocalDateTime.now());
        sessionMapper.insert(session);

        String resumeSummary = promptBuilder.buildResumeSummary(req.getResumeId());
        QuestionPlan plan = aiService.plan(resumeSummary, jobTitle, jdText,
                req.getInterviewType(), req.getDifficulty(), req.getQuestionCount());

        List<InterviewQuestion> questions = new ArrayList<>();
        for (QuestionPlan.Question q : plan.getQuestions()) {
            InterviewQuestion entity = new InterviewQuestion();
            entity.setSessionId(session.getId());
            entity.setSeqNo(q.getSeq());
            entity.setQuestionText(q.getText());
            entity.setDimension(q.getDimension());
            entity.setFollowUpCount(0);
            entity.setStatus("ASKED");
            questionMapper.insert(entity);
            questions.add(entity);
        }

        InterviewQuestion first = questions.get(0);
        insertInterviewerMessage(session.getId(), first, first.getQuestionText(), false);

        return toVO(session, jobTitle, null);
    }

    public InterviewSessionVO get(Long userId, Long id) {
        InterviewSession s = requireOwned(userId, id);
        return toVO(s, jobTitleOf(s), reportIdOf(s.getId()));
    }

    public MessagesVO messages(Long userId, Long id) {
        InterviewSession s = requireOwned(userId, id);
        MessagesVO vo = new MessagesVO();
        vo.setSession(toVO(s, jobTitleOf(s), reportIdOf(s.getId())));
        List<MessagesVO.InterviewMessageVO> list = new ArrayList<>();
        for (InterviewMessage m : messageMapper.selectList(new LambdaQueryWrapper<InterviewMessage>()
                .eq(InterviewMessage::getSessionId, id)
                .orderByAsc(InterviewMessage::getSeqNo))) {
            list.add(MessagesVO.InterviewMessageVO.of(m));
        }
        vo.setMessages(list);
        return vo;
    }

    @Transactional
    public Map<String, Object> answer(Long userId, Long sessionId, String content) {
        InterviewSession s = requireOwned(userId, sessionId);
        if (!"IN_PROGRESS".equals(s.getStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "面试已结束");
        }

        Integer nextSeq = messageMapper.selectList(new LambdaQueryWrapper<InterviewMessage>()
                        .eq(InterviewMessage::getSessionId, sessionId)
                        .orderByDesc(InterviewMessage::getSeqNo)
                        .last("LIMIT 1"))
                .stream().findFirst().map(m -> m.getSeqNo() + 1).orElse(1);

        InterviewQuestion current = questionMapper.selectOne(new LambdaQueryWrapper<InterviewQuestion>()
                .eq(InterviewQuestion::getSessionId, sessionId)
                .eq(InterviewQuestion::getSeqNo, s.getCurrentSeq()));

        InterviewMessage answerMsg = new InterviewMessage();
        answerMsg.setSessionId(sessionId);
        answerMsg.setQuestionId(current == null ? null : current.getId());
        answerMsg.setSeqNo(nextSeq);
        answerMsg.setSpeaker("CANDIDATE");
        answerMsg.setContent(content);
        answerMsg.setIsFollowUp(false);
        messageMapper.insert(answerMsg);

        TurnResult turn = current == null ? new TurnResult()
                : aiService.judge(current.getQuestionText(), content,
                current.getFollowUpCount() == null ? 0 : current.getFollowUpCount());

        if (Boolean.TRUE.equals(turn.getNeedFollowUp())) {
            insertInterviewerMessage(sessionId, current, turn.getFollowUp(), true);
            questionMapper.update(null, new LambdaUpdateWrapper<InterviewQuestion>()
                    .eq(InterviewQuestion::getId, current.getId())
                    .setSql("follow_up_count = follow_up_count + 1"));
        } else {
            if (current != null) {
                questionMapper.update(null, new LambdaUpdateWrapper<InterviewQuestion>()
                        .eq(InterviewQuestion::getId, current.getId())
                        .set(InterviewQuestion::getStatus, "ANSWERED"));
            }
            int nextQuestionSeq = s.getCurrentSeq() + 1;
            if (nextQuestionSeq > s.getQuestionCount()) {
                endSession(s, "COMPLETED");
            } else {
                sessionMapper.update(null, new LambdaUpdateWrapper<InterviewSession>()
                        .eq(InterviewSession::getId, sessionId)
                        .set(InterviewSession::getCurrentSeq, nextQuestionSeq));
                InterviewQuestion next = questionMapper.selectOne(new LambdaQueryWrapper<InterviewQuestion>()
                        .eq(InterviewQuestion::getSessionId, sessionId)
                        .eq(InterviewQuestion::getSeqNo, nextQuestionSeq));
                if (next != null) {
                    insertInterviewerMessage(sessionId, next, next.getQuestionText(), false);
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("messageId", answerMsg.getId());
        result.put("queued", true);
        return result;
    }

    @Transactional
    public Map<String, Object> finish(Long userId, Long sessionId) {
        InterviewSession s = requireOwned(userId, sessionId);
        if (!"IN_PROGRESS".equals(s.getStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "面试已结束");
        }
        InterviewReport report = endSession(s, "ABORTED");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("sessionId", sessionId);
        result.put("status", "ABORTED");
        result.put("reportId", report.getId());
        return result;
    }

    @Transactional
    public void delete(Long userId, Long sessionId) {
        InterviewSession s = requireOwned(userId, sessionId);
        if ("IN_PROGRESS".equals(s.getStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "进行中的面试不能删除");
        }
        sessionMapper.update(null, new LambdaUpdateWrapper<InterviewSession>()
                .eq(InterviewSession::getId, sessionId)
                .set(InterviewSession::getDeletedAt, LocalDateTime.now()));
        reportService.revokeAllGrantsForSession(sessionId);
    }

    private InterviewReport endSession(InterviewSession s, String status) {
        sessionMapper.update(null, new LambdaUpdateWrapper<InterviewSession>()
                .eq(InterviewSession::getId, s.getId())
                .set(InterviewSession::getStatus, status)
                .set(InterviewSession::getEndedAt, LocalDateTime.now()));

        InterviewReport report = new InterviewReport();
        report.setSessionId(s.getId());
        report.setStatus("GENERATING");
        report.setModel("deepseek-flash");
        reportMapper.insert(report);

        Long reportId = report.getId();
        reportService.submitGenerate(reportId);
        return report;
    }

    private void insertInterviewerMessage(Long sessionId, InterviewQuestion question,
                                         String content, boolean followUp) {
        Integer seq = messageMapper.selectList(new LambdaQueryWrapper<InterviewMessage>()
                        .eq(InterviewMessage::getSessionId, sessionId)
                        .orderByDesc(InterviewMessage::getSeqNo)
                        .last("LIMIT 1"))
                .stream().findFirst().map(m -> m.getSeqNo() + 1).orElse(1);

        InterviewMessage msg = new InterviewMessage();
        msg.setSessionId(sessionId);
        msg.setQuestionId(question == null ? null : question.getId());
        msg.setSeqNo(seq);
        msg.setSpeaker("INTERVIEWER");
        msg.setContent(content == null ? "" : content);
        msg.setIsFollowUp(followUp);
        messageMapper.insert(msg);
    }

    private InterviewSession requireOwned(Long userId, Long id) {
        InterviewSession s = sessionMapper.selectById(id);
        if (s == null || s.getDeletedAt() != null || !s.getSeekerId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "面试不存在");
        }
        return s;
    }

    private String jobTitleOf(InterviewSession s) {
        if (s.getJobId() == null) {
            return "自定义岗位";
        }
        Job job = jobMapper.selectById(s.getJobId());
        return job == null ? "自定义岗位" : job.getTitle();
    }

    private Long reportIdOf(Long sessionId) {
        InterviewReport r = reportMapper.selectOne(new LambdaQueryWrapper<InterviewReport>()
                .eq(InterviewReport::getSessionId, sessionId));
        return r == null ? null : r.getId();
    }

    private InterviewSessionVO toVO(InterviewSession s, String jobTitle, Long reportId) {
        return InterviewSessionVO.of(s, jobTitle, reportId);
    }
}