package com.zhimian.interview.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateInterviewRequest {

    @NotNull(message = "不能为空")
    private Long resumeId;

    private Long jobId;

    @Size(max = 5000, message = "最多 5000 字")
    private String jdText;

    @NotNull(message = "不能为空")
    private String interviewType;

    @NotNull(message = "不能为空")
    private String difficulty;

    @NotNull(message = "不能为空")
    private Integer questionCount;
}