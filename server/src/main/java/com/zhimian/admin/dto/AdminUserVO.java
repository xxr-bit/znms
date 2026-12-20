package com.zhimian.admin.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminUserVO {

    private Long id;
    private String username;
    private String email;
    private String phone;
    private String role;
    private String status;
    private String companyName;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
}