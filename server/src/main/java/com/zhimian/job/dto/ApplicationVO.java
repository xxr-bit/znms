package com.zhimian.job.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApplicationVO {

    private Long id;
    private JobSummary job;
    private Long resumeId;
    private String status;
    private Integer matchScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    public static class JobSummary {
        private Long id;
        private String title;
        private CompanySummary company;
    }

    @Data
    public static class CompanySummary {
        private Long id;
        private String name;
    }
}