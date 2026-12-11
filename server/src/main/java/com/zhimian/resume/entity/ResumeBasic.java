package com.zhimian.resume.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("resume_basic")
public class ResumeBasic {

    @TableId
    @JsonIgnore
    private Long resumeId;
    private String fullName;
    private String phone;
    private String email;
    private String city;
    private BigDecimal yearsExp;
    private String educationLevel;
    private String jobIntention;
    private String selfEvaluation;
}