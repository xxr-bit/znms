package com.zhimian.interview.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhimian.common.BizException;
import com.zhimian.interview.entity.InterviewMessage;
import com.zhimian.interview.entity.InterviewSession;
import com.zhimian.interview.mapper.InterviewMessageMapper;
import com.zhimian.interview.mapper.InterviewSessionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executor;

@Service
public class InterviewStreamService {

    private static final Logger log = LoggerFactory.getLogger(InterviewStreamService.class);
    private static final long WAIT_TIMEOUT_MS = 15_000;
    private static final long POLL_INTERVAL_MS = 300;

    private final InterviewSessionMapper sessionMapper;
    private final InterviewMessageMapper messageMapper;
    private final Executor taskExecutor;

    public InterviewStreamService(InterviewSessionMapper sessionMapper,
                                  InterviewMessageMapper messageMapper,
                                  @Qualifier("taskExecutor") Executor taskExecutor) {
        this.sessionMapper = sessionMapper;
        this.messageMapper = messageMapper;
        this.taskExecutor = taskExecutor;
    }

    public SseEmitter stream(Long userId, Long sessionId, int afterSeq) {
        InterviewSession session = sessionMapper.selectById(sessionId);
        if (session == null || session.getDeletedAt() != null || !session.getSeekerId().equals(userId)) {
            throw new BizException(1004, "面试不存在");
        }

        SseEmitter emitter = new SseEmitter(60_000L);
        taskExecutor.execute(() -> run(emitter, sessionId, afterSeq));
        return emitter;
    }

    private void run(SseEmitter emitter, Long sessionId, int afterSeq) {
        try {
            InterviewMessage message = awaitMessage(sessionId, afterSeq);
            if (message == null) {
                sendError(emitter, 1006, "未收到面试官回复");
                emitter.complete();
                return;
            }

            String content = message.getContent() == null ? "" : message.getContent();
            int step = 4;
            for (int i = 0; i < content.length(); i += step) {
                String chunk = content.substring(i, Math.min(i + step, content.length()));
                emitter.send(SseEmitter.event().name("token").data(Map.of("text", chunk)));
                Thread.sleep(40);
            }

            InterviewSession session = sessionMapper.selectById(sessionId);
            Map<String, Object> done = new LinkedHashMap<>();
            done.put("messageId", message.getId());
            done.put("questionId", message.getQuestionId());
            done.put("action", Boolean.TRUE.equals(message.getIsFollowUp()) ? "FOLLOW_UP" : "NEXT");
            done.put("finished", session != null && !"IN_PROGRESS".equals(session.getStatus()));
            done.put("currentSeq", session == null ? 0 : session.getCurrentSeq());
            emitter.send(SseEmitter.event().name("done").data(done));
            emitter.complete();
        } catch (IOException e) {
            log.debug("SSE 客户端已断开 sessionId={}", sessionId);
            emitter.completeWithError(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            emitter.completeWithError(e);
        } catch (Exception e) {
            log.warn("SSE 推送失败 sessionId={}: {}", sessionId, e.getMessage());
            try {
                sendError(emitter, 1009, "AI 服务异常");
            } catch (Exception ignored) {
            }
            emitter.complete();
        }
    }

    private InterviewMessage awaitMessage(Long sessionId, int afterSeq) throws InterruptedException {
        long deadline = System.currentTimeMillis() + WAIT_TIMEOUT_MS;
        while (System.currentTimeMillis() < deadline) {
            InterviewMessage m = messageMapper.selectOne(new LambdaQueryWrapper<InterviewMessage>()
                    .eq(InterviewMessage::getSessionId, sessionId)
                    .eq(InterviewMessage::getSpeaker, "INTERVIEWER")
                    .gt(InterviewMessage::getSeqNo, afterSeq)
                    .orderByAsc(InterviewMessage::getSeqNo)
                    .last("LIMIT 1"));
            if (m != null) {
                return m;
            }
            Thread.sleep(POLL_INTERVAL_MS);
        }
        return null;
    }

    private void sendError(SseEmitter emitter, int code, String message) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", code);
        body.put("message", message);
        emitter.send(SseEmitter.event().name("error").data(body));
    }
}