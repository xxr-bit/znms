package com.zhimian.common;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ConfigService {

    private final JdbcTemplate jdbcTemplate;

    public ConfigService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int getInt(String key, int defaultValue) {
        try {
            String v = jdbcTemplate.queryForObject(
                    "SELECT config_value FROM sys_config WHERE config_key = ?", String.class, key);
            return v == null ? defaultValue : Integer.parseInt(v.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }
}