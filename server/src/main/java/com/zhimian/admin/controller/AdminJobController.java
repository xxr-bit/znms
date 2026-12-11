package com.zhimian.admin.controller;

import com.zhimian.admin.dto.AdminJobVO;
import com.zhimian.admin.dto.ApplicantVO;
import com.zhimian.admin.dto.JobUpsertRequest;
import com.zhimian.admin.service.AdminJobService;
import com.zhimian.common.ApiResponse;
import com.zhimian.common.PageVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/jobs")
public class AdminJobController {

    private final AdminJobService jobService;

    public AdminJobController(AdminJobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ApiResponse<PageVO<AdminJobVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return ApiResponse.ok(jobService.list(status,
                Math.max(page, 1), Math.min(Math.max(size, 1), 100)));
    }

    @PostMapping
    public ApiResponse<AdminJobVO> create(@RequestBody JobUpsertRequest req) {
        return ApiResponse.ok(jobService.create(req));
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminJobVO> get(@PathVariable Long id) {
        return ApiResponse.ok(jobService.get(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<AdminJobVO> update(@PathVariable Long id,
                                          @RequestBody JobUpsertRequest req) {
        return ApiResponse.ok(jobService.update(id, req));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id,
                                          @RequestBody Map<String, String> body) {
        jobService.updateStatus(id, body.get("status"));
        return ApiResponse.ok();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        jobService.delete(id);
        return ApiResponse.ok();
    }

    @GetMapping("/{id}/applications")
    public ApiResponse<PageVO<ApplicantVO>> applications(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return ApiResponse.ok(jobService.applications(id,
                Math.max(page, 1), Math.min(Math.max(size, 1), 100), status));
    }
}