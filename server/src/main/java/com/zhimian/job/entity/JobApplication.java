package com.zhimian.job.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job_application")
public class JobApplication {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long jobId;
    private Long seekerId;
    private Long resumeId;
    private String status;
    private Integer matchScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}