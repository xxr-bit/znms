package com.zhimian.admin.controller;

import com.zhimian.admin.dto.AdminCompanyVO;
import com.zhimian.admin.service.AdminCompanyAuditService;
import com.zhimian.common.ApiResponse;
import com.zhimian.common.PageVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/companies")
public class AdminCompanyAuditController {

    private final AdminCompanyAuditService service;

    public AdminCompanyAuditController(AdminCompanyAuditService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<PageVO<AdminCompanyVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String auditStatus) {
        return ApiResponse.ok(service.list(auditStatus,
                Math.max(page, 1), Math.min(Math.max(size, 1), 100)));
    }

    @PutMapping("/{id}/audit")
    public ApiResponse<Void> audit(@PathVariable Long id, @RequestBody Map<String, String> body) {
        service.audit(id, body.get("auditStatus"), body.get("remark"));
        return ApiResponse.ok();
    }
}