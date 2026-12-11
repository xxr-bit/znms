package com.zhimian.admin.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class JobUpsertRequest {

    private String title;
    private String description;
    private String city;
    private Integer salaryMin;
    private Integer salaryMax;
    private String expRequired;
    private String educationRequired;
    private Integer headcount;
    private List<String> skills = new ArrayList<>();
    private String status;
}