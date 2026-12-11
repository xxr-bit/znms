package com.zhimian.admin.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InvitationCreateRequest {

    private Long seekerId;
    private Long jobId;
    private String message;
    private LocalDateTime expectedTime;
}