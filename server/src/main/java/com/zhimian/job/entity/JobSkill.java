package com.zhimian.job.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("job_skill")
public class JobSkill {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long jobId;
    private String skillName;
    private Boolean required;
}