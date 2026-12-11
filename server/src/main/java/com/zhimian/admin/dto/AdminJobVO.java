package com.zhimian.admin.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class AdminJobVO {

    private Long id;
    private String title;
    private String description;
    private String city;
    private Integer salaryMin;
    private Integer salaryMax;
    private String expRequired;
    private String educationRequired;
    private Integer headcount;
    private String status;
    private Integer applyCount;
    private Integer invitationCount;
    private Integer viewCount;
    private List<String> skills = new ArrayList<>();
    private LocalDateTime publishedAt;
    private LocalDateTime updatedAt;
}