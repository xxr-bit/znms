package com.zhimian.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("interview_report")
public class InterviewReport {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private Integer overallScore;
    private String grade;
    private Integer dimProfessional;
    private Integer dimExpression;
    private Integer dimProject;
    private Integer dimMatch;
    private Integer dimAdaptability;
    private String summary;
    private String improvementJson;
    private String recommendJson;
    private String status;
    private String model;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}