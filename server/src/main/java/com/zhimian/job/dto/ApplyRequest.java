package com.zhimian.job.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplyRequest {

    @NotNull(message = "不能为空")
    private Long jobId;

    @NotNull(message = "不能为空")
    private Long resumeId;
}