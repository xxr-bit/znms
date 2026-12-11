package com.zhimian.common;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * 每日配额：按 (user_id, usage_date, quota_type) 计数。
 */
@Service
public class QuotaService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private final JdbcTemplate jdbcTemplate;

    public QuotaService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int used(Long userId, String type) {
        Integer v = jdbcTemplate.query(
                "SELECT used_count FROM sys_quota_usage WHERE user_id=? AND usage_date=? AND quota_type=?",
                rs -> rs.next() ? rs.getInt(1) : 0,
                userId, LocalDate.now(ZONE), type);
        return v == null ? 0 : v;
    }

    public int remaining(Long userId, String type, int limit) {
        return Math.max(0, limit - used(userId, type));
    }

    /**
     * 消耗一次配额；超限抛 1005。
     */
    public void consume(Long userId, String type, int limit) {
        LocalDate today = LocalDate.now(ZONE);
        int updated = jdbcTemplate.update(
                "UPDATE sys_quota_usage SET used_count = used_count + 1 "
                        + "WHERE user_id=? AND usage_date=? AND quota_type=? AND used_count < ?",
                userId, today, type, limit);
        if (updated > 0) {
            return;
        }
        try {
            jdbcTemplate.update(
                    "INSERT INTO sys_quota_usage(user_id, usage_date, quota_type, used_count) VALUES(?,?,?,1)",
                    userId, today, type);
        } catch (DuplicateKeyException e) {
            int retry = jdbcTemplate.update(
                    "UPDATE sys_quota_usage SET used_count = used_count + 1 "
                            + "WHERE user_id=? AND usage_date=? AND quota_type=? AND used_count < ?",
                    userId, today, type, limit);
            if (retry == 0) {
                throw new BizException(ErrorCode.QUOTA_EXCEEDED, "今日次数已用完，明日 00:00 重置");
            }
        }
    }
}