package com.zhimian.interview.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class ReportVO {

    private Long id;
    private Long sessionId;
    private String status;
    private Integer overallScore;
    private String grade;
    private Map<String, Integer> dimensions;
    private String summary;
    private List<Map<String, String>> improvements;
    private List<String> recommendations;
    private List<QuestionEvalVO> questions;
    private List<GrantVO> grants;
    private LocalDateTime createdAt;

    @Data
    public static class QuestionEvalVO {
        private Long questionId;
        private Integer seqNo;
        private String questionText;
        private Integer score;
        private String highlights;
        private String issues;
        private String referencePoints;
    }

    @Data
    public static class GrantVO {
        private Long companyId;
        private String companyName;
        private String status;
        private LocalDateTime grantedAt;
    }
}