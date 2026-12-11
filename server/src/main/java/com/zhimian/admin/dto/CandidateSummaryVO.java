package com.zhimian.admin.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class CandidateSummaryVO {

    private Long seekerId;
    private String name;
    private String targetPosition;
    private BigDecimal yearsExp;
    private String educationLevel;
    private String city;
    private List<String> skills = new ArrayList<>();
    private Integer completenessScore;
    private Integer matchScore;
    private LocalDateTime lastActiveAt;
    private Boolean applied = false;
}