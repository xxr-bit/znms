package com.zhimian.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("report_grant")
public class ReportGrant {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reportId;
    private Long seekerId;
    private Long companyId;
    private String status;
    private LocalDateTime grantedAt;
    private LocalDateTime revokedAt;
}