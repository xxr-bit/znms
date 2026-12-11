package com.zhimian.job.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.common.PageVO;
import com.zhimian.job.dto.ApplicationVO;
import com.zhimian.job.dto.ApplyRequest;
import com.zhimian.job.service.ApplicationService;
import com.zhimian.security.UserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ApiResponse<ApplicationVO> apply(@Valid @RequestBody ApplyRequest req) {
        return ApiResponse.ok(applicationService.apply(
                UserContext.requireUserId(), req.getJobId(), req.getResumeId()));
    }

    @GetMapping
    public ApiResponse<PageVO<ApplicationVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 1);
        return ApiResponse.ok(applicationService.list(
                UserContext.requireUserId(), safePage, safeSize, status));
    }

    @PutMapping("/{id}/withdraw")
    public ApiResponse<Void> withdraw(@PathVariable Long id) {
        applicationService.withdraw(UserContext.requireUserId(), id);
        return ApiResponse.ok();
    }
}