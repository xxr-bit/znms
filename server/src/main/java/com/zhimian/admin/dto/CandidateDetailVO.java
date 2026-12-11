package com.zhimian.admin.dto;

import com.zhimian.resume.entity.ResumeBasic;
import com.zhimian.resume.entity.ResumeEducation;
import com.zhimian.resume.entity.ResumeExperience;
import com.zhimian.resume.entity.ResumeProject;
import com.zhimian.resume.entity.ResumeSkill;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class CandidateDetailVO {

    private Long seekerId;
    private String name;
    private String targetPosition;
    private BigDecimal yearsExp;
    private String educationLevel;
    private String city;
    private String phone;
    private String email;
    private Boolean contactUnlocked;
    private Boolean resumePublic;
    private ResumeView resume;
    private RuleMatch ruleMatch;
    private ReportSummary reportSummary;

    @Data
    public static class ResumeView {
        private ResumeBasic basic;
        private List<ResumeEducation> educations;
        private List<ResumeExperience> experiences;
        private List<ResumeProject> projects;
        private List<ResumeSkill> skills;
    }

    @Data
    public static class RuleMatch {
        private Integer totalScore;
        private Map<String, Integer> dimensions;
        private List<String> hits;
        private List<String> gaps;
    }

    @Data
    public static class ReportSummary {
        private Long reportId;
        private Integer overallScore;
        private String grade;
        private Map<String, Integer> dimensions;
    }
}