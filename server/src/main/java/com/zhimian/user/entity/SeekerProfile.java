package com.zhimian.user.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("seeker_profile")
public class SeekerProfile {

    @TableId
    @JsonIgnore
    private Long userId;

    private String targetPosition;
    private BigDecimal yearsExp;
    private String educationLevel;
    private String city;
    private String techDirection;
    private String selfIntro;
}