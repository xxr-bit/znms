package com.zhimian.interview.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.interview.dto.GrantRequest;
import com.zhimian.interview.dto.ReportVO;
import com.zhimian.interview.service.ReportService;
import com.zhimian.security.UserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/{id}")
    public ApiResponse<ReportVO> get(@PathVariable Long id) {
        return ApiResponse.ok(reportService.get(UserContext.requireUserId(), id));
    }

    @PostMapping("/{id}/retry")
    public ApiResponse<Void> retry(@PathVariable Long id) {
        reportService.retry(UserContext.requireUserId(), id);
        return ApiResponse.ok();
    }

    @GetMapping("/{id}/grants")
    public ApiResponse<List<ReportVO.GrantVO>> grants(@PathVariable Long id) {
        ReportVO report = reportService.get(UserContext.requireUserId(), id);
        return ApiResponse.ok(report.getGrants());
    }

    @PostMapping("/{id}/grants")
    public ApiResponse<List<ReportVO.GrantVO>> addGrants(@PathVariable Long id,
                                                         @Valid @RequestBody GrantRequest req) {
        return ApiResponse.ok(reportService.addGrants(
                UserContext.requireUserId(), id, req.getCompanyIds()));
    }

    @DeleteMapping("/{id}/grants/{companyId}")
    public ApiResponse<List<ReportVO.GrantVO>> removeGrant(@PathVariable Long id,
                                                           @PathVariable Long companyId) {
        return ApiResponse.ok(reportService.removeGrant(
                UserContext.requireUserId(), id, companyId));
    }
}