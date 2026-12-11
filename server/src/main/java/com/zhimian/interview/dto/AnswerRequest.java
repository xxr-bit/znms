package com.zhimian.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AnswerRequest {

    @NotBlank(message = "不能为空")
    @Size(max = 2000, message = "最多 2000 字")
    private String content;
}