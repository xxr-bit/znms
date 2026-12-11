package com.zhimian.job.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class JobBriefVO {

    private Long id;
    private String title;
    private CompanyBrief company;
    private String city;
    private Integer salaryMin;
    private Integer salaryMax;
    private String expRequired;
    private String educationRequired;
    private List<String> skills = new ArrayList<>();
    private LocalDateTime publishedAt;
    private Boolean applied = false;
    private String applicationStatus;
}