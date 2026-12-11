package com.zhimian.user.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@TableName("seeker_privacy")
public class SeekerPrivacy {

    @TableId
    @JsonIgnore
    private Long userId;

    private Boolean resumePublic;
    private Boolean allowContactView;
}