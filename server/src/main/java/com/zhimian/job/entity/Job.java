package com.zhimian.job.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job")
public class Job {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long companyId;
    private Long publisherId;
    private String title;
    private String description;
    private String city;
    private Integer salaryMin;
    private Integer salaryMax;
    private String expRequired;
    private String educationRequired;
    private Integer headcount;
    private String status;
    private Integer viewCount;
    private Integer applyCount;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}