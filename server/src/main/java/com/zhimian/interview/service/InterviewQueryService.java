package com.zhimian.interview.service;

import com.zhimian.common.PageVO;
import com.zhimian.interview.dto.InterviewHistoryVO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;

@Service
public class InterviewQueryService {

    private final JdbcTemplate jdbcTemplate;

    public InterviewQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public PageVO<InterviewHistoryVO> history(Long userId, int pageNo, int size) {
        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM interview_session WHERE seeker_id=? AND deleted_at IS NULL",
                Long.class, userId);

        String sql = "SELECT s.id, j.title AS job_title, s.interview_type, s.difficulty, "
                + "s.question_count, s.status, r.id AS report_id, r.overall_score, r.grade, "
                + "s.started_at, s.ended_at "
                + "FROM interview_session s "
                + "LEFT JOIN job j ON j.id = s.job_id "
                + "LEFT JOIN interview_report r ON r.session_id = s.id "
                + "WHERE s.seeker_id = ? AND s.deleted_at IS NULL "
                + "ORDER BY s.started_at DESC, s.id DESC LIMIT ? OFFSET ?";

        List<InterviewHistoryVO> list = jdbcTemplate.query(sql, (rs, rowNum) -> {
            InterviewHistoryVO vo = new InterviewHistoryVO();
            vo.setId(rs.getLong("id"));
            vo.setJobTitle(rs.getString("job_title"));
            vo.setInterviewType(rs.getString("interview_type"));
            vo.setDifficulty(rs.getString("difficulty"));
            vo.setQuestionCount(rs.getInt("question_count"));
            vo.setStatus(rs.getString("status"));
            long reportId = rs.getLong("report_id");
            vo.setReportId(rs.wasNull() ? null : reportId);
            int score = rs.getInt("overall_score");
            vo.setOverallScore(rs.wasNull() ? null : score);
            vo.setGrade(rs.getString("grade"));
            Timestamp st = rs.getTimestamp("started_at");
            vo.setStartedAt(st == null ? null : st.toLocalDateTime());
            Timestamp et = rs.getTimestamp("ended_at");
            vo.setEndedAt(et == null ? null : et.toLocalDateTime());
            return vo;
        }, userId, size, (long) (pageNo - 1) * size);

        return PageVO.of(list, total == null ? 0 : total, pageNo, size);
    }
}