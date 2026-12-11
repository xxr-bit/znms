package com.zhimian.invitation.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.common.PageVO;
import com.zhimian.invitation.dto.InvitationVO;
import com.zhimian.invitation.service.InvitationQueryService;
import com.zhimian.security.UserContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {

    private final InvitationQueryService invitationQueryService;

    public InvitationController(InvitationQueryService invitationQueryService) {
        this.invitationQueryService = invitationQueryService;
    }

    @GetMapping
    public ApiResponse<PageVO<InvitationVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 1);
        return ApiResponse.ok(invitationQueryService.list(
                UserContext.requireUserId(), safePage, safeSize, status));
    }

    @PutMapping("/{id}/accept")
    public ApiResponse<Void> accept(@PathVariable Long id) {
        invitationQueryService.accept(UserContext.requireUserId(), id);
        return ApiResponse.ok();
    }

    @PutMapping("/{id}/reject")
    public ApiResponse<Void> reject(@PathVariable Long id) {
        invitationQueryService.reject(UserContext.requireUserId(), id);
        return ApiResponse.ok();
    }
}