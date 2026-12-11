package com.zhimian.dashboard.service;

import com.zhimian.common.ConfigService;
import com.zhimian.common.QuotaService;
import com.zhimian.notification.service.NotificationService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final JdbcTemplate jdbcTemplate;
    private final QuotaService quotaService;
    private final ConfigService configService;
    private final NotificationService notificationService;

    public DashboardService(JdbcTemplate jdbcTemplate, QuotaService quotaService,
                            ConfigService configService, NotificationService notificationService) {
        this.jdbcTemplate = jdbcTemplate;
        this.quotaService = quotaService;
        this.configService = configService;
        this.notificationService = notificationService;
    }

    public Map<String, Object> dashboard(Long userId) {
        Map<String, Object> result = new LinkedHashMap<>();

        Long defaultResumeId = jdbcTemplate.query(
                "SELECT id FROM resume WHERE user_id=? AND deleted_at IS NULL "
                        + "ORDER BY is_default DESC, updated_at DESC LIMIT 1",
                rs -> rs.next() ? rs.getLong(1) : null,
                userId);
        result.put("hasResume", defaultResumeId != null);
        result.put("defaultResumeId", defaultResumeId == null ? 0L : defaultResumeId);

        int interviewLimit = configService.getInt("quota.interview.daily", 2);
        int parseLimit = configService.getInt("quota.resume_parse.daily", 5);
        Map<String, Object> quota = new LinkedHashMap<>();
        quota.put("interviewUsed", quotaService.used(userId, "INTERVIEW"));
        quota.put("interviewLimit", interviewLimit);
        quota.put("parseUsed", quotaService.used(userId, "RESUME_PARSE"));
        quota.put("parseLimit", parseLimit);
        result.put("quota", quota);

        result.put("recentInterviews", recentInterviews(userId));

        Map<String, Long> unread = notificationService.unreadCounts(userId);
        result.put("unreadInvitations", unread.getOrDefault("invitation", 0L));
        result.put("unreadNotifications", unread.getOrDefault("notification", 0L));
        return result;
    }

    private List<Map<String, Object>> recentInterviews(Long userId) {
        String sql = "SELECT s.id, j.title AS job_title, s.status, r.id AS report_id, "
                + "r.overall_score, r.grade, s.started_at "
                + "FROM interview_session s "
                + "LEFT JOIN job j ON j.id = s.job_id "
                + "LEFT JOIN interview_report r ON r.session_id = s.id "
                + "WHERE s.seeker_id = ? AND s.deleted_at IS NULL "
                + "ORDER BY s.started_at DESC, s.id DESC LIMIT 3";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", rs.getLong("id"));
            m.put("jobTitle", rs.getString("job_title"));
            m.put("status", rs.getString("status"));
            long reportId = rs.getLong("report_id");
            m.put("reportId", rs.wasNull() ? null : reportId);
            int score = rs.getInt("overall_score");
            m.put("overallScore", rs.wasNull() ? null : score);
            m.put("grade", rs.getString("grade"));
            m.put("startedAt", toLocal(rs.getTimestamp("started_at")));
            return m;
        }, userId);
    }

    static LocalDateTime toLocal(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}