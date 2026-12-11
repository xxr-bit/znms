package com.zhimian.user.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.security.UserContext;
import com.zhimian.user.dto.ChangePasswordRequest;
import com.zhimian.user.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AuthService authService;

    public AccountController(AuthService authService) {
        this.authService = authService;
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        authService.changePassword(UserContext.requireUserId(),
                req.getOldPassword(), req.getNewPassword());
        return ApiResponse.ok();
    }
}