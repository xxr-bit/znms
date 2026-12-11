package com.zhimian.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("report_question_eval")
public class ReportQuestionEval {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reportId;
    private Long questionId;
    private Integer score;
    private String highlights;
    private String issues;
    private String referencePoints;
}