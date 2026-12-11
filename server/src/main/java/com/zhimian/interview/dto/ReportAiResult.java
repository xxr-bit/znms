package com.zhimian.interview.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ReportAiResult {

    private Dimensions dimensions = new Dimensions();
    private String summary;
    private List<Improvement> improvements = new ArrayList<>();
    private List<String> recommendations = new ArrayList<>();
    private List<QuestionEval> questions = new ArrayList<>();

    @Data
    public static class Dimensions {
        private Integer professional = 0;
        private Integer expression = 0;
        private Integer project = 0;
        private Integer match = 0;
        private Integer adaptability = 0;
    }

    @Data
    public static class Improvement {
        private String priority;
        private String content;
    }

    @Data
    public static class QuestionEval {
        private Integer seqNo;
        private Integer score;
        private String highlights;
        private String issues;
        private String referencePoints;
    }
}