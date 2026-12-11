package com.zhimian.admin.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApplicantVO {

    private Long id;
    private Long seekerId;
    private String seekerName;
    private Long resumeId;
    private String status;
    private Integer matchScore;
    private LocalDateTime createdAt;
}