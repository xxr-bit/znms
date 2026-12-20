package com.zhimian.admin.service;

import com.zhimian.admin.support.AdminAuth;
import com.zhimian.admin.support.AuditLogger;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminConfigService {

    private final AdminAuth adminAuth;
    private final JdbcTemplate jdbcTemplate;
    private final AuditLogger auditLogger;

    public AdminConfigService(AdminAuth adminAuth, JdbcTemplate jdbcTemplate, AuditLogger auditLogger) {
        this.adminAuth = adminAuth;
        this.jdbcTemplate = jdbcTemplate;
        this.auditLogger = auditLogger;
    }

    public List<Map<String, Object>> list() {
        adminAuth.requireAdmin();
        return jdbcTemplate.query(
                "SELECT config_key, config_value, description FROM sys_config ORDER BY config_key",
                (rs, i) -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("key", rs.getString("config_key"));
                    m.put("value", rs.getString("config_value"));
                    m.put("description", rs.getString("description"));
                    return m;
                });
    }

    @Transactional
    public List<Map<String, Object>> update(List<Map<String, String>> items) {
        adminAuth.requireAdmin();
        if (items == null || items.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "没有要更新的配置项");
        }
        List<Map<String, Object>> changed = new ArrayList<>();
        for (Map<String, String> item : items) {
            String key = item.get("key");
            String value = item.get("value");
            if (key == null || key.isBlank() || value == null) {
                throw new BizException(ErrorCode.PARAM_ERROR, "配置项格式错误");
            }
            Long exists = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM sys_config WHERE config_key=?", Long.class, key);
            if (exists == null || exists == 0) {
                throw new BizException(ErrorCode.PARAM_ERROR, "非法配置项: " + key);
            }
            String v = value.trim();
            try {
                int n = Integer.parseInt(v);
                if (n < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                throw new BizException(ErrorCode.PARAM_ERROR, "配置值必须是非负整数: " + key);
            }
            jdbcTemplate.update("UPDATE sys_config SET config_value=? WHERE config_key=?", v, key);
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("key", key);
            c.put("value", v);
            changed.add(c);
        }
        auditLogger.operation(adminAuth.currentUserId(), "ADMIN", "UPDATE_CONFIG", "CONFIG", null, changed);
        return list();
    }
}