package com.zhimian.admin.service;

import com.zhimian.admin.dto.AdminUserVO;
import com.zhimian.admin.support.AdminAuth;
import com.zhimian.admin.support.AuditLogger;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.PageVO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AdminUserService {

    private static final String BASE_SQL = """
            SELECT u.id, u.username, u.email, u.phone, u.role, u.status, u.created_at, u.last_login_at,
                   (SELECT c.name FROM recruiter_profile rp JOIN company c ON c.id = rp.company_id
                    WHERE rp.user_id = u.id LIMIT 1) AS company_name
            FROM sys_user u
            WHERE u.deleted_at IS NULL
            """;

    private final AdminAuth adminAuth;
    private final JdbcTemplate jdbcTemplate;
    private final AuditLogger auditLogger;
    private final SecureRandom random = new SecureRandom();

    public AdminUserService(AdminAuth adminAuth, JdbcTemplate jdbcTemplate, AuditLogger auditLogger) {
        this.adminAuth = adminAuth;
        this.jdbcTemplate = jdbcTemplate;
        this.auditLogger = auditLogger;
    }

    public PageVO<AdminUserVO> list(String role, String status, String keyword, int pageNo, int size) {
        adminAuth.requireAdmin();
        StringBuilder where = new StringBuilder();
        List<Object> args = new ArrayList<>();
        if (role != null && !role.isBlank()) {
            where.append(" AND u.role = ?");
            args.add(role.trim());
        }
        if (status != null && !status.isBlank()) {
            where.append(" AND u.status = ?");
            args.add(status.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            String kw = "%" + keyword.trim() + "%";
            where.append(" AND (u.username LIKE ? OR u.email LIKE ? OR EXISTS (")
                    .append("SELECT 1 FROM recruiter_profile rp2 JOIN company c2 ON c2.id = rp2.company_id ")
                    .append("WHERE rp2.user_id = u.id AND c2.name LIKE ?))");
            args.add(kw);
            args.add(kw);
            args.add(kw);
        }

        List<Object> countArgs = new ArrayList<>(args);
        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user u WHERE u.deleted_at IS NULL" + where,
                Long.class, countArgs.toArray());

        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(size);
        pageArgs.add((long) (pageNo - 1) * size);

        String sql = BASE_SQL + where + " ORDER BY u.id DESC LIMIT ? OFFSET ?";
        List<AdminUserVO> list = jdbcTemplate.query(sql, (rs, i) -> {
            AdminUserVO vo = new AdminUserVO();
            vo.setId(rs.getLong("id"));
            vo.setUsername(rs.getString("username"));
            vo.setEmail(maskEmail(rs.getString("email")));
            vo.setPhone(maskPhone(rs.getString("phone")));
            vo.setRole(rs.getString("role"));
            vo.setStatus(rs.getString("status"));
            vo.setCompanyName(rs.getString("company_name"));
            vo.setCreatedAt(toLocal(rs.getTimestamp("created_at")));
            vo.setLastLoginAt(toLocal(rs.getTimestamp("last_login_at")));
            return vo;
        }, pageArgs.toArray());

        return PageVO.of(list, total == null ? 0 : total, pageNo, size);
    }

    @Transactional
    public void updateStatus(Long targetId, String status, String reason) {
        adminAuth.requireAdmin();
        Long adminId = adminAuth.currentUserId();
        if (status == null || (!"ACTIVE".equals(status) && !"BANNED".equals(status))) {
            throw new BizException(ErrorCode.PARAM_ERROR, "状态只能是 ACTIVE 或 BANNED");
        }
        Map<String, Object> target = findUser(targetId);
        if (target == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if (targetId.equals(adminId)) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "不能封禁自己");
        }
        if ("ADMIN".equals(target.get("role"))) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "不能封禁管理员账号");
        }

        if ("BANNED".equals(status)) {
            jdbcTemplate.update(
                    "UPDATE sys_user SET status='BANNED', token_version = token_version + 1 WHERE id=?",
                    targetId);
        } else {
            jdbcTemplate.update("UPDATE sys_user SET status='ACTIVE' WHERE id=?", targetId);
        }
        auditLogger.operation(adminId, "ADMIN",
                "BANNED".equals(status) ? "BAN_USER" : "UNBAN_USER",
                "USER", targetId, Map.of("reason", reason == null ? "" : reason));
    }

    @Transactional
    public void updateRole(Long targetId, String role, Long companyId) {
        adminAuth.requireAdmin();
        Long adminId = adminAuth.currentUserId();
        if (role == null || (!"SEEKER".equals(role) && !"RECRUITER".equals(role))) {
            throw new BizException(ErrorCode.PARAM_ERROR, "角色只能是 SEEKER 或 RECRUITER");
        }
        Map<String, Object> target = findUser(targetId);
        if (target == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if ("ADMIN".equals(target.get("role"))) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "不能调整管理员角色");
        }
        if ("RECRUITER".equals(role)) {
            if (companyId == null) {
                throw new BizException(ErrorCode.PARAM_ERROR, "转为招聘方时必须指定企业");
            }
            Long exists = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM company WHERE id=? AND deleted_at IS NULL",
                    Long.class, companyId);
            if (exists == null || exists == 0) {
                throw new BizException(ErrorCode.NOT_FOUND, "企业不存在");
            }
            jdbcTemplate.update(
                    "INSERT INTO recruiter_profile(user_id, company_id) VALUES(?,?) "
                            + "ON DUPLICATE KEY UPDATE company_id = VALUES(company_id)",
                    targetId, companyId);
        }
        jdbcTemplate.update(
                "UPDATE sys_user SET role=?, token_version = token_version + 1 WHERE id=?",
                role, targetId);

        auditLogger.operation(adminId, "ADMIN", "CHANGE_ROLE", "USER", targetId,
                Map.of("from", String.valueOf(target.get("role")), "to", role,
                        "companyId", companyId == null ? "" : companyId));
    }

    @Transactional
    public String resetPassword(Long targetId) {
        adminAuth.requireAdmin();
        Long adminId = adminAuth.currentUserId();
        Map<String, Object> target = findUser(targetId);
        if (target == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if ("ADMIN".equals(target.get("role"))) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "不能重置管理员密码");
        }
        String tempPassword = generatePassword();
        String hash = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                .encode(tempPassword);
        jdbcTemplate.update(
                "UPDATE sys_user SET password_hash=?, token_version = token_version + 1 WHERE id=?",
                hash, targetId);
        auditLogger.operation(adminId, "ADMIN", "RESET_PASSWORD", "USER", targetId, null);
        return tempPassword;
    }

    private Map<String, Object> findUser(Long id) {
        List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT id, username, role, status FROM sys_user WHERE id=? AND deleted_at IS NULL", id);
        return list.isEmpty() ? null : list.get(0);
    }

    private String generatePassword() {
        char[] letters = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz".toCharArray();
        char[] digits = "23456789".toCharArray();
        StringBuilder sb = new StringBuilder();
        sb.append(letters[random.nextInt(letters.length)]);
        sb.append(digits[random.nextInt(digits.length)]);
        String all = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
        for (int i = 0; i < 6; i++) {
            sb.append(all.charAt(random.nextInt(all.length())));
        }
        return sb.toString();
    }

    private LocalDateTime toLocal(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private String maskEmail(String email) {
        if (email == null) {
            return null;
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return email;
        }
        return email.charAt(0) + "***" + email.substring(at);
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}