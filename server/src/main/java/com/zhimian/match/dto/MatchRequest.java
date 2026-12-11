package com.zhimian.match.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MatchRequest {

    @NotNull(message = "不能为空")
    private Long resumeId;

    private Long jobId;

    @Size(max = 5000, message = "最多 5000 字")
    private String jdText;
}