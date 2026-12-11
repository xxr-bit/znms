package com.zhimian.job.dto;

import lombok.Data;

@Data
public class CompanyBrief {

    private Long id;
    private String name;
    private String industry;
    private String scale;
    private String city;
}