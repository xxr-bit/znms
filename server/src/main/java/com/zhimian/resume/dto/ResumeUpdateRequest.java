package com.zhimian.resume.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ResumeUpdateRequest {

    private String title;

    private Basic basic = new Basic();
    private List<Education> educations = new ArrayList<>();
    private List<Experience> experiences = new ArrayList<>();
    private List<Project> projects = new ArrayList<>();
    private List<Skill> skills = new ArrayList<>();

    @Data
    public static class Basic {
        private String fullName;
        private String phone;
        private String email;
        private String city;
        private BigDecimal yearsExp;
        private String educationLevel;
        private String jobIntention;
        private String selfEvaluation;
    }

    @Data
    public static class Education {
        private Long id;
        private String school;
        private String major;
        private String degree;
        private String startDate;
        private String endDate;
        private String description;
        private Integer sortOrder;
    }

    @Data
    public static class Experience {
        private Long id;
        private String company;
        private String position;
        private String startDate;
        private String endDate;
        private String description;
        private String achievements;
        private Integer sortOrder;
    }

    @Data
    public static class Project {
        private Long id;
        private String projectName;
        private String roleName;
        private String startDate;
        private String endDate;
        private String description;
        private String techStack;
        private String achievements;
        private Integer sortOrder;
    }

    @Data
    public static class Skill {
        private Long id;
        private String skillName;
        private String level;
        private Integer sortOrder;
    }
}