package com.zhimian.admin.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhimian.admin.dto.AuditLogVO;
import com.zhimian.admin.support.AdminAuth;
import com.zhimian.common.PageVO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminAuditService {

    private static final String UNION = """
            SELECT 'LOGIN' AS type, l.id AS id, l.user_id AS operator_id, l.username AS operator_name,
                   CONCAT(l.result, CASE WHEN l.reason IS NULL OR l.reason = '' THEN '' ELSE CONCAT(' · ', l.reason) END) AS action,
                   NULL AS target_type, NULL AS target_id, NULL AS detail, l.ip AS ip, l.created_at AS created_at
            FROM sys_login_log l
            UNION ALL
            SELECT 'OPERATION', o.id, o.operator_id, NULL, o.action, o.target_type, o.target_id, o.detail, o.ip, o.created_at
            FROM sys_operation_log o
            UNION ALL
            SELECT 'ACCESS', a.id, a.viewer_id, NULL, CONCAT('VIEW_', a.target_type), a.target_type, a.target_id, NULL, NULL, a.created_at
            FROM sys_audit_access_log a
            """;

    private final AdminAuth adminAuth;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public AdminAuditService(AdminAuth adminAuth, JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.adminAuth = adminAuth;
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    public PageVO<AuditLogVO> logs(String type, Long operatorId, String startTime, String endTime,
                                   int pageNo, int size) {
        adminAuth.requireAdmin();
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (type != null && !type.isBlank()) {
            where.append(" AND t.type = ?");
            args.add(type.trim().toUpperCase());
        }
        if (operatorId != null) {
            where.append(" AND t.operator_id = ?");
            args.add(operatorId);
        }
        LocalDateTime start = parseTime(startTime);
        if (start != null) {
            where.append(" AND t.created_at >= ?");
            args.add(start);
        }
        LocalDateTime end = parseTime(endTime);
        if (end != null) {
            where.append(" AND t.created_at <= ?");
            args.add(end);
        }

        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM (" + UNION + ") t" + where, Long.class, args.toArray());

        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(size);
        pageArgs.add((long) (pageNo - 1) * size);

        String sql = "SELECT t.*, COALESCE(t.operator_name, u.username) AS display_name "
                + "FROM (" + UNION + ") t LEFT JOIN sys_user u ON u.id = t.operator_id"
                + where + " ORDER BY t.created_at DESC, t.id DESC LIMIT ? OFFSET ?";

        List<AuditLogVO> list = jdbcTemplate.query(sql, (rs, i) -> {
            AuditLogVO vo = new AuditLogVO();
            vo.setId(rs.getLong("id"));
            vo.setType(rs.getString("type"));
            long opId = rs.getLong("operator_id");
            vo.setOperatorId(rs.wasNull() ? null : opId);
            String name = rs.getString("display_name");
            vo.setOperatorName(name == null ? rs.getString("operator_name") : name);
            vo.setAction(rs.getString("action"));
            vo.setTargetType(rs.getString("target_type"));
            long targetId = rs.getLong("target_id");
            vo.setTargetId(rs.wasNull() ? null : targetId);
            vo.setDetail(parseDetail(rs.getString("detail")));
            vo.setIp(rs.getString("ip"));
            Timestamp ts = rs.getTimestamp("created_at");
            vo.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
            return vo;
        }, pageArgs.toArray());

        return PageVO.of(list, total == null ? 0 : total, pageNo, size);
    }

    private Object parseDetail(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (Exception e) {
            return json;
        }
    }

    private LocalDateTime parseTime(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        String v = s.trim();
        try {
            return OffsetDateTime.parse(v).atZoneSameInstant(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
        } catch (Exception ignored) {
        }
        try {
            return LocalDateTime.parse(v);
        } catch (Exception ignored) {
        }
        return null;
    }
}