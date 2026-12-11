package com.zhimian.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuthResponse {

    private String token;
    private LocalDateTime expiresAt;
    private UserVO user;
}