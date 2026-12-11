package com.zhimian.invitation.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InvitationVO {

    private Long id;
    private JobSummary job;
    private CompanySummary company;
    private String message;
    private LocalDateTime expectedTime;
    private String status;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;

    @Data
    public static class JobSummary {
        private Long id;
        private String title;
    }

    @Data
    public static class CompanySummary {
        private Long id;
        private String name;
        private String city;
    }
}