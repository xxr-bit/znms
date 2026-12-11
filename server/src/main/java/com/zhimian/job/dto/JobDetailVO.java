package com.zhimian.job.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class JobDetailVO extends JobBriefVO {

    private String description;
    private Integer headcount;
}