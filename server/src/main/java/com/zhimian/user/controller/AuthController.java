package com.zhimian.user.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.security.UserContext;
import com.zhimian.user.dto.AuthResponse;
import com.zhimian.user.dto.LoginRequest;
import com.zhimian.user.dto.RecruiterRegisterRequest;
import com.zhimian.user.dto.RegisterRequest;
import com.zhimian.user.dto.UserVO;
import com.zhimian.user.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ApiResponse.ok(authService.register(req));
    }

    @PostMapping("/register/recruiter")
    public ApiResponse<AuthResponse> registerRecruiter(
            @Valid @RequestBody RecruiterRegisterRequest req) {
        return ApiResponse.ok(authService.registerRecruiter(req));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok(authService.login(req));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    public ApiResponse<UserVO> me() {
        return ApiResponse.ok(authService.me(UserContext.requireUserId()));
    }
}