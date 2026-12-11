package com.zhimian.match.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class MatchResultVO {

    private Long id;
    private Long resumeId;
    private Long jobId;
    private Integer totalScore;
    private String grade;
    private Map<String, Integer> dimensions;
    private List<String> hits;
    private List<String> gaps;
    private List<String> suggestions;
    private String model;
    private LocalDateTime createdAt;

    public static String grade(int score) {
        if (score >= 85) {
            return "高匹配";
        }
        if (score >= 70) {
            return "较匹配";
        }
        if (score >= 60) {
            return "一般";
        }
        return "低匹配";
    }
}