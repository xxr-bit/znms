package com.zhimian.admin.controller;

import com.zhimian.admin.service.AdminCompanyService;
import com.zhimian.common.ApiResponse;
import com.zhimian.job.entity.Company;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminCompanyController {

    private final AdminCompanyService companyService;

    public AdminCompanyController(AdminCompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping("/company")
    public ApiResponse<Company> get() {
        return ApiResponse.ok(companyService.getCompany());
    }

    @PutMapping("/company")
    public ApiResponse<Company> update(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(companyService.updateCompany(body));
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.ok(companyService.dashboard());
    }
}