package com.zhimian.interview.dto;

import lombok.Data;

@Data
public class TurnResult {

    private Boolean needFollowUp = false;
    private String followUp;
}