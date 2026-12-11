package com.zhimian.resume.dto;

import com.zhimian.resume.entity.Resume;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResumeVO {

    private Long id;
    private String title;
    private String fileName;
    private String fileType;
    private Integer fileSize;
    private String parseStatus;
    private String parseError;
    private Boolean isDefault;
    private Integer completenessScore;
    private String completenessLabel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ResumeVO of(Resume r) {
        ResumeVO vo = new ResumeVO();
        vo.setId(r.getId());
        vo.setTitle(r.getTitle());
        vo.setFileName(r.getFileName());
        vo.setFileType(r.getFileType());
        vo.setFileSize(r.getFileSize());
        vo.setParseStatus(r.getParseStatus());
        vo.setParseError(r.getParseError());
        vo.setIsDefault(Boolean.TRUE.equals(r.getIsDefault()));
        vo.setCompletenessScore(r.getCompletenessScore());
        vo.setCompletenessLabel(label(r.getCompletenessScore()));
        vo.setCreatedAt(r.getCreatedAt());
        vo.setUpdatedAt(r.getUpdatedAt());
        return vo;
    }

    public static String label(Integer score) {
        if (score == null) {
            return null;
        }
        if (score >= 90) {
            return "优秀";
        }
        if (score >= 70) {
            return "良好";
        }
        if (score >= 40) {
            return "一般";
        }
        return "待完善";
    }
}