package com.zhimian.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@TableName("resume_project")
public class ResumeProject {

    @TableId(type = IdType.AUTO)
    private Long id;
    @JsonIgnore
    private Long resumeId;
    private String projectName;
    private String roleName;
    private String startDate;
    private String endDate;
    private String description;
    private String techStack;
    private String achievements;
    private Integer sortOrder;
}