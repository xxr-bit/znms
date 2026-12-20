package com.zhimian.admin.controller;

import com.zhimian.admin.dto.AuditLogVO;
import com.zhimian.admin.service.AdminAuditService;
import com.zhimian.common.ApiResponse;
import com.zhimian.common.PageVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/audit")
public class AdminAuditController {

    private final AdminAuditService auditService;

    public AdminAuditController(AdminAuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/logs")
    public ApiResponse<PageVO<AuditLogVO>> logs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long operatorId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return ApiResponse.ok(auditService.logs(type, operatorId, startTime, endTime,
                Math.max(page, 1), Math.min(Math.max(size, 1), 100)));
    }
}