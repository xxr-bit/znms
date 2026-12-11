package com.zhimian.match.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MatchAiResult {

    private Dimensions dimensions = new Dimensions();
    private List<String> hits = new ArrayList<>();
    private List<String> gaps = new ArrayList<>();
    private List<String> suggestions = new ArrayList<>();

    @Data
    public static class Dimensions {
        private Integer skill = 0;
        private Integer experience = 0;
        private Integer education = 0;
        private Integer project = 0;
    }
}