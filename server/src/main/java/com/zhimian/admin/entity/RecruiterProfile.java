package com.zhimian.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@TableName("recruiter_profile")
public class RecruiterProfile {

    @TableId
    @JsonIgnore
    private Long userId;
    private Long companyId;
    private String realName;
    private String positionTitle;
    private String phone;
}