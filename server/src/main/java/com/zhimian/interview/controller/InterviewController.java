package com.zhimian.interview.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.common.PageVO;
import com.zhimian.interview.dto.InterviewHistoryVO;
import com.zhimian.interview.service.InterviewQueryService;
import com.zhimian.security.UserContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewQueryService interviewQueryService;

    public InterviewController(InterviewQueryService interviewQueryService) {
        this.interviewQueryService = interviewQueryService;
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
}