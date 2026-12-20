package com.zhimian.admin.controller;

import com.zhimian.admin.dto.AdminUserVO;
import com.zhimian.admin.service.AdminUserService;
import com.zhimian.common.ApiResponse;
import com.zhimian.common.PageVO;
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
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService userService;

    public AdminUserController(AdminUserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageVO<AdminUserVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(userService.list(role, status, keyword,
                Math.max(page, 1), Math.min(Math.max(size, 1), 100)));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        userService.updateStatus(id, body.get("status"), body.get("reason"));
        return ApiResponse.ok();
    }

    @PutMapping("/{id}/role")
    public ApiResponse<Void> updateRole(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Object role = body.get("role");
        Long companyId = body.get("companyId") == null ? null : Long.valueOf(body.get("companyId").toString());
        userService.updateRole(id, role == null ? null : role.toString(), companyId);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/reset-password")
    public ApiResponse<Map<String, String>> resetPassword(@PathVariable Long id) {
        return ApiResponse.ok(Map.of("tempPassword", userService.resetPassword(id)));
    }
}