package com.zhimian.interview.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class GrantRequest {

    @NotEmpty(message = "请选择企业")
    private List<Long> companyIds;
}