package com.zhimian.interview.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewHistoryVO {

    private Long id;
    private String jobTitle;
    private String interviewType;
    private String difficulty;
    private Integer questionCount;
    private String status;
    private Long reportId;
    private Integer overallScore;
    private String grade;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
}