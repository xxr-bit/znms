package com.zhimian.interview.dto;

import com.zhimian.interview.entity.InterviewMessage;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class MessagesVO {

    private InterviewSessionVO session;
    private List<InterviewMessageVO> messages;

    @Data
    public static class InterviewMessageVO {
        private Long id;
        private Long questionId;
        private Integer seqNo;
        private String speaker;
        private String content;
        private Boolean isFollowUp;
        private LocalDateTime createdAt;

        public static InterviewMessageVO of(InterviewMessage m) {
            InterviewMessageVO vo = new InterviewMessageVO();
            vo.setId(m.getId());
            vo.setQuestionId(m.getQuestionId());
            vo.setSeqNo(m.getSeqNo());
            vo.setSpeaker(m.getSpeaker());
            vo.setContent(m.getContent());
            vo.setIsFollowUp(Boolean.TRUE.equals(m.getIsFollowUp()));
            vo.setCreatedAt(m.getCreatedAt());
            return vo;
        }
    }
}