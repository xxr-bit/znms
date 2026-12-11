package com.zhimian.resume.dto;

import com.zhimian.resume.entity.Resume;
import com.zhimian.resume.entity.ResumeBasic;
import com.zhimian.resume.entity.ResumeEducation;
import com.zhimian.resume.entity.ResumeExperience;
import com.zhimian.resume.entity.ResumeProject;
import com.zhimian.resume.entity.ResumeSkill;
import lombok.Data;

import java.util.List;

@Data
public class ResumeDetailVO {

    private Long id;
    private String title;
    private String fileName;
    private String parseStatus;
    private Boolean isDefault;
    private Integer completenessScore;
    private String completenessLabel;
    private ResumeBasic basic;
    private List<ResumeEducation> educations;
    private List<ResumeExperience> experiences;
    private List<ResumeProject> projects;
    private List<ResumeSkill> skills;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;

    public static ResumeDetailVO of(Resume r, ResumeBasic basic,
                                    List<ResumeEducation> educations,
                                    List<ResumeExperience> experiences,
                                    List<ResumeProject> projects,
                                    List<ResumeSkill> skills) {
        ResumeDetailVO vo = new ResumeDetailVO();
        vo.setId(r.getId());
        vo.setTitle(r.getTitle());
        vo.setFileName(r.getFileName());
        vo.setParseStatus(r.getParseStatus());
        vo.setIsDefault(Boolean.TRUE.equals(r.getIsDefault()));
        vo.setCompletenessScore(r.getCompletenessScore());
        vo.setCompletenessLabel(ResumeVO.label(r.getCompletenessScore()));
        vo.setBasic(basic);
        vo.setEducations(educations);
        vo.setExperiences(experiences);
        vo.setProjects(projects);
        vo.setSkills(skills);
        vo.setCreatedAt(r.getCreatedAt());
        vo.setUpdatedAt(r.getUpdatedAt());
        return vo;
    }
}