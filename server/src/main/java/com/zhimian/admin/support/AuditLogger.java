package com.zhimian.admin.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 三类审计日志的统一写入：登录日志、操作日志、敏感访问日志。
 */
@Component
public class AuditLogger {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public AuditLogger(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    public void login(Long userId, String username, String result, String reason) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO sys_login_log(user_id, username, ip, user_agent, result, reason) VALUES(?,?,?,?,?,?)",
                    userId, username, ip(), userAgent(), result, reason);
        } catch (Exception ignored) {
        }
    }

    public void operation(Long operatorId, String role, String action,
                          String targetType, Long targetId, Object detail) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO sys_operation_log(operator_id, operator_role, action, target_type, target_id, detail, ip) "
                            + "VALUES(?,?,?,?,?,?,?)",
                    operatorId, role, action, targetType, targetId, toJson(detail), ip());
        } catch (Exception ignored) {
        }
    }

    public void access(Long viewerId, String viewerRole, Long targetUserId,
                       String targetType, Long targetId, String reason) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO sys_audit_access_log(viewer_id, viewer_role, target_user_id, target_type, target_id, reason) "
                            + "VALUES(?,?,?,?,?,?)",
                    viewerId, viewerRole, targetUserId, targetType, targetId, reason);
        } catch (Exception ignored) {
        }
    }

    private String toJson(Object detail) {
        if (detail == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(detail);
        } catch (Exception e) {
            return null;
        }
    }

    private String ip() {
        HttpServletRequest req = currentRequest();
        if (req == null) {
            return null;
        }
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }

    private String userAgent() {
        HttpServletRequest req = currentRequest();
        if (req == null) {
            return null;
        }
        String ua = req.getHeader("User-Agent");
        return ua == null ? null : (ua.length() > 250 ? ua.substring(0, 250) : ua);
    }

    private HttpServletRequest currentRequest() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attrs == null ? null : attrs.getRequest();
        } catch (Exception e) {
            return null;
        }
    }
}