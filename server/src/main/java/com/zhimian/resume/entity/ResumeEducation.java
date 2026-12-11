package com.zhimian.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@TableName("resume_education")
public class ResumeEducation {

    @TableId(type = IdType.AUTO)
    private Long id;
    @JsonIgnore
    private Long resumeId;
    private String school;
    private String major;
    private String degree;
    private String startDate;
    private String endDate;
    private String description;
    private Integer sortOrder;
}