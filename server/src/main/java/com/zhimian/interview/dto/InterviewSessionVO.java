package com.zhimian.interview.dto;

import com.zhimian.interview.entity.InterviewSession;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewSessionVO {

    private Long id;
    private Long resumeId;
    private Long jobId;
    private String jobTitle;
    private String interviewType;
    private String difficulty;
    private Integer questionCount;
    private String status;
    private Integer currentSeq;
    private Long reportId;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    public static InterviewSessionVO of(InterviewSession s, String jobTitle, Long reportId) {
        InterviewSessionVO vo = new InterviewSessionVO();
        vo.setId(s.getId());
        vo.setResumeId(s.getResumeId());
        vo.setJobId(s.getJobId());
        vo.setJobTitle(jobTitle);
        vo.setInterviewType(s.getInterviewType());
        vo.setDifficulty(s.getDifficulty());
        vo.setQuestionCount(s.getQuestionCount());
        vo.setStatus(s.getStatus());
        vo.setCurrentSeq(s.getCurrentSeq());
        vo.setReportId(reportId);
        vo.setStartedAt(s.getStartedAt());
        vo.setEndedAt(s.getEndedAt());
        return vo;
    }
}