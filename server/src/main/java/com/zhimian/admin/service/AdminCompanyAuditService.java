package com.zhimian.admin.service;

import com.zhimian.admin.dto.AdminCompanyVO;
import com.zhimian.admin.support.AdminAuth;
import com.zhimian.admin.support.AuditLogger;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.PageVO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AdminCompanyAuditService {

    private final AdminAuth adminAuth;
    private final JdbcTemplate jdbcTemplate;
    private final AuditLogger auditLogger;

    public AdminCompanyAuditService(AdminAuth adminAuth, JdbcTemplate jdbcTemplate, AuditLogger auditLogger) {
        this.adminAuth = adminAuth;
        this.jdbcTemplate = jdbcTemplate;
        this.auditLogger = auditLogger;
    }

    public PageVO<AdminCompanyVO> list(String auditStatus, int pageNo, int size) {
        adminAuth.requireAdmin();
        StringBuilder where = new StringBuilder(" WHERE c.deleted_at IS NULL");
        List<Object> args = new ArrayList<>();
        if (auditStatus != null && !auditStatus.isBlank()) {
            where.append(" AND c.audit_status = ?");
            args.add(auditStatus.trim());
        }

        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM company c" + where, Long.class, args.toArray());

        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(size);
        pageArgs.add((long) (pageNo - 1) * size);

        String sql = "SELECT c.id, c.name, c.industry, c.city, c.audit_status, c.audit_remark, c.created_at, "
                + "(SELECT COUNT(*) FROM recruiter_profile rp WHERE rp.company_id = c.id) AS recruiter_count "
                + "FROM company c" + where + " ORDER BY c.created_at DESC, c.id DESC LIMIT ? OFFSET ?";

        List<AdminCompanyVO> list = jdbcTemplate.query(sql, (rs, i) -> {
            AdminCompanyVO vo = new AdminCompanyVO();
            vo.setId(rs.getLong("id"));
            vo.setName(rs.getString("name"));
            vo.setIndustry(rs.getString("industry"));
            vo.setCity(rs.getString("city"));
            vo.setAuditStatus(rs.getString("audit_status"));
            vo.setAuditRemark(rs.getString("audit_remark"));
            vo.setRecruiterCount(rs.getInt("recruiter_count"));
            Timestamp ts = rs.getTimestamp("created_at");
            vo.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
            return vo;
        }, pageArgs.toArray());

        return PageVO.of(list, total == null ? 0 : total, pageNo, size);
    }

    @Transactional
    public void audit(Long companyId, String auditStatus, String remark) {
        adminAuth.requireAdmin();
        Long adminId = adminAuth.currentUserId();
        if (auditStatus == null || (!"APPROVED".equals(auditStatus) && !"REJECTED".equals(auditStatus))) {
            throw new BizException(ErrorCode.PARAM_ERROR, "审核结果只能是 APPROVED 或 REJECTED");
        }
        Long exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM company WHERE id=? AND deleted_at IS NULL",
                Long.class, companyId);
        if (exists == null || exists == 0) {
            throw new BizException(ErrorCode.NOT_FOUND, "企业不存在");
        }

        jdbcTemplate.update(
                "UPDATE company SET audit_status=?, audit_remark=?, audited_by=?, audited_at=? WHERE id=?",
                auditStatus, remark, adminId, LocalDateTime.now(), companyId);

        auditLogger.operation(adminId, "ADMIN",
                "APPROVED".equals(auditStatus) ? "APPROVE_COMPANY" : "REJECT_COMPANY",
                "COMPANY", companyId, Map.of("remark", remark == null ? "" : remark));

        List<Long> recruiters = jdbcTemplate.query(
                "SELECT user_id FROM recruiter_profile WHERE company_id=?",
                (rs, i) -> rs.getLong(1), companyId);

        // 审核通过后，该企业招聘方的账号状态由 PENDING 置为 ACTIVE
        if ("APPROVED".equals(auditStatus)) {
            for (Long uid : recruiters) {
                jdbcTemplate.update(
                        "UPDATE sys_user SET status='ACTIVE' WHERE id=? AND role='RECRUITER' AND status='PENDING'",
                        uid);
            }
        }

        String title = "APPROVED".equals(auditStatus) ? "企业审核通过" : "企业审核未通过";
        String content = "APPROVED".equals(auditStatus)
                ? "你的企业已通过审核，现在可以发布职位"
                : "你的企业未通过审核" + (remark == null || remark.isBlank() ? "" : "：" + remark);
        for (Long uid : recruiters) {
            jdbcTemplate.update(
                    "INSERT INTO sys_notification(user_id, type, title, content, biz_type, biz_id) "
                            + "VALUES(?,?,?,?,?,?)",
                    uid, "COMPANY_AUDITED", title, content, null, companyId);
        }
    }
}