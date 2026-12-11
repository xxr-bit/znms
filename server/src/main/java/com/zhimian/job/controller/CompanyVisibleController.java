package com.zhimian.job.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.interview.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies")
public class CompanyVisibleController {

    private final ReportService reportService;

    public CompanyVisibleController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/visible")
    public ApiResponse<List<Map<String, Object>>> visible() {
        return ApiResponse.ok(reportService.visibleCompanies());
    }
}