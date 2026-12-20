package com.zhimian.admin.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminCompanyVO {

    private Long id;
    private String name;
    private String industry;
    private String city;
    private String auditStatus;
    private String auditRemark;
    private Integer recruiterCount;
    private LocalDateTime createdAt;
}