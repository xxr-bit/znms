package com.zhimian.interview.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.common.PageVO;
import com.zhimian.interview.dto.AnswerRequest;
import com.zhimian.interview.dto.CreateInterviewRequest;
import com.zhimian.interview.dto.InterviewHistoryVO;
import com.zhimian.interview.dto.InterviewSessionVO;
import com.zhimian.interview.dto.MessagesVO;
import com.zhimian.interview.service.InterviewQueryService;
import com.zhimian.interview.service.InterviewService;
import com.zhimian.security.UserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewQueryService interviewQueryService;
    private final InterviewService interviewService;

    public InterviewController(InterviewQueryService interviewQueryService,
                               InterviewService interviewService) {
        this.interviewQueryService = interviewQueryService;
        this.interviewService = interviewService;
    }

    @GetMapping
    public ApiResponse<PageVO<InterviewHistoryVO>> history(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 1);
        return ApiResponse.ok(interviewQueryService.history(
                UserContext.requireUserId(), safePage, safeSize));
    }

    @PostMapping
    public ApiResponse<InterviewSessionVO> create(@Valid @RequestBody CreateInterviewRequest req) {
        return ApiResponse.ok(interviewService.create(UserContext.requireUserId(), req));
    }

    @GetMapping("/{id}")
    public ApiResponse<InterviewSessionVO> get(@PathVariable Long id) {
        return ApiResponse.ok(interviewService.get(UserContext.requireUserId(), id));
    }

    @GetMapping("/{id}/messages")
    public ApiResponse<MessagesVO> messages(@PathVariable Long id) {
        return ApiResponse.ok(interviewService.messages(UserContext.requireUserId(), id));
    }

    @PostMapping("/{id}/answers")
    public ApiResponse<Map<String, Object>> answer(@PathVariable Long id,
                                                   @Valid @RequestBody AnswerRequest req) {
        return ApiResponse.ok(interviewService.answer(
                UserContext.requireUserId(), id, req.getContent()));
    }

    @PostMapping("/{id}/finish")
    public ApiResponse<Map<String, Object>> finish(@PathVariable Long id) {
        return ApiResponse.ok(interviewService.finish(UserContext.requireUserId(), id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        interviewService.delete(UserContext.requireUserId(), id);
        return ApiResponse.ok();
    }
}