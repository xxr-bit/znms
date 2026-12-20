package com.zhimian.admin.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditLogVO {

    private Long id;
    private String type;
    private Long operatorId;
    private String operatorName;
    private String action;
    private String targetType;
    private Long targetId;
    private Object detail;
    private String ip;
    private LocalDateTime createdAt;
}