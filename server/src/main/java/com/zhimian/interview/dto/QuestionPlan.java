package com.zhimian.interview.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class QuestionPlan {

    private List<Question> questions = new ArrayList<>();

    @Data
    public static class Question {
        private Integer seq;
        private String dimension;
        private String text;
    }
}