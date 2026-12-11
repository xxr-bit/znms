package com.zhimian.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("match_result")
public class MatchResult {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long seekerId;
    private Long resumeId;
    private Long jobId;
    private String jdText;
    private Integer totalScore;
    private Integer dimSkill;
    private Integer dimExp;
    private Integer dimEdu;
    private Integer dimProject;
    private String gapJson;
    private String suggestionJson;
    private String model;
    private LocalDateTime createdAt;
}