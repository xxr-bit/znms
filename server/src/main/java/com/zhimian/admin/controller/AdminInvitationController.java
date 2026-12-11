package com.zhimian.admin.controller;

import com.zhimian.admin.dto.AdminInvitationVO;
import com.zhimian.admin.dto.InvitationCreateRequest;
import com.zhimian.admin.service.AdminInvitationService;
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

@RestController
@RequestMapping("/api/admin/invitations")
public class AdminInvitationController {

    private final AdminInvitationService invitationService;

    public AdminInvitationController(AdminInvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping
    public ApiResponse<AdminInvitationVO> create(@RequestBody InvitationCreateRequest req) {
        return ApiResponse.ok(invitationService.create(req));
    }

    @GetMapping
    public ApiResponse<PageVO<AdminInvitationVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long jobId) {
        return ApiResponse.ok(invitationService.list(status, jobId,
                Math.max(page, 1), Math.min(Math.max(size, 1), 100)));
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long id) {
        invitationService.cancel(id);
        return ApiResponse.ok();
    }
}