package com.zhimian.job.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.common.PageVO;
import com.zhimian.job.dto.JobBriefVO;
import com.zhimian.job.dto.JobDetailVO;
import com.zhimian.job.service.JobService;
import com.zhimian.security.UserContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ApiResponse<PageVO<JobBriefVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String expRequired) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 1);
        return ApiResponse.ok(jobService.page(UserContext.requireUserId(),
                safePage, safeSize, keyword, city, expRequired));
    }

    @GetMapping("/{id}")
    public ApiResponse<JobDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(jobService.detail(UserContext.requireUserId(), id));
    }
}