package com.zhimian.admin.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminInvitationVO {

    private Long id;
    private Long seekerId;
    private String seekerName;
    private Long jobId;
    private String jobTitle;
    private String message;
    private String status;
    private LocalDateTime expectedTime;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}