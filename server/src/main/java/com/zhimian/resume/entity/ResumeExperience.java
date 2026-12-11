package com.zhimian.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@TableName("resume_experience")
public class ResumeExperience {

    @TableId(type = IdType.AUTO)
    private Long id;
    @JsonIgnore
    private Long resumeId;
    private String company;
    private String position;
    private String startDate;
    private String endDate;
    private String description;
    private String achievements;
    private Integer sortOrder;
}