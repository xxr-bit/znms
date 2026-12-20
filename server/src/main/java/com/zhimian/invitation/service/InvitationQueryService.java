package com.zhimian.invitation.service;

import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.PageVO;
import com.zhimian.invitation.dto.InvitationVO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InvitationQueryService {

    private final JdbcTemplate jdbcTemplate;

    public InvitationQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public PageVO<InvitationVO> list(Long userId, int pageNo, int size, String status) {
        // 惰性过期：查询前把已到期仍未处理的邀约置为 EXPIRED
        jdbcTemplate.update(
                "UPDATE invitation SET status='EXPIRED' WHERE seeker_id=? AND status='PENDING' AND expires_at < NOW()",
                userId);

        StringBuilder where = new StringBuilder(" WHERE i.seeker_id = ?");
        Object[] countArgs;
        if (status != null && !status.isBlank()) {
            where.append(" AND i.status = ?");
            countArgs = new Object[]{userId, status.trim()};
        } else {
            countArgs = new Object[]{userId};
        }

        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM invitation i" + where, Long.class, countArgs);

        String sql = "SELECT i.id, i.job_id, j.title AS job_title, i.company_id, c.name AS company_name, "
                + "c.city AS company_city, i.message, i.expected_time, i.status, i.expires_at, i.created_at "
                + "FROM invitation i "
                + "LEFT JOIN job j ON j.id = i.job_id "
                + "LEFT JOIN company c ON c.id = i.company_id"
                + where
                + " ORDER BY (i.status = 'PENDING') DESC, i.created_at DESC LIMIT ? OFFSET ?";

        Object[] args = new Object[countArgs.length + 2];
        System.arraycopy(countArgs, 0, args, 0, countArgs.length);
        args[countArgs.length] = size;
        args[countArgs.length + 1] = (long) (pageNo - 1) * size;

        List<InvitationVO> list = jdbcTemplate.query(sql, (rs, rowNum) -> {
            InvitationVO vo = new InvitationVO();
            vo.setId(rs.getLong("id"));
            InvitationVO.JobSummary job = new InvitationVO.JobSummary();
            long jobId = rs.getLong("job_id");
            job.setId(rs.wasNull() ? null : jobId);
            job.setTitle(rs.getString("job_title"));
            vo.setJob(job);
            InvitationVO.CompanySummary company = new InvitationVO.CompanySummary();
            long companyId = rs.getLong("company_id");
            company.setId(rs.wasNull() ? null : companyId);
            company.setName(rs.getString("company_name"));
            company.setCity(rs.getString("company_city"));
            vo.setCompany(company);
            vo.setMessage(rs.getString("message"));
            vo.setExpectedTime(toLocal(rs.getTimestamp("expected_time")));
            vo.setStatus(rs.getString("status"));
            vo.setExpiresAt(toLocal(rs.getTimestamp("expires_at")));
            vo.setCreatedAt(toLocal(rs.getTimestamp("created_at")));
            return vo;
        }, args);

        return PageVO.of(list, total == null ? 0 : total, pageNo, size);
    }

    private java.time.LocalDateTime toLocal(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    @Transactional
    public void accept(Long userId, Long id) {
        respond(userId, id, "ACCEPTED", "INVITATION_ACCEPTED", "候选人已接受邀约");
    }

    @Transactional
    public void reject(Long userId, Long id) {
        respond(userId, id, "REJECTED", "INVITATION_REJECTED", "候选人已拒绝邀约");
    }

    private void respond(Long userId, Long id, String status, String notifyType, String notifyTitle) {
        List<Long> ids = jdbcTemplate.query(
                "SELECT id FROM invitation WHERE id=? AND seeker_id=?",
                (rs, i) -> rs.getLong(1), id, userId);
        if (ids.isEmpty()) {
            throw new BizException(ErrorCode.NOT_FOUND, "邀约不存在");
        }
        List<Object[]> rows = jdbcTemplate.query(
                "SELECT status, expires_at, recruiter_id, job_id FROM invitation WHERE id=?",
                (rs, i) -> new Object[]{rs.getString(1), rs.getTimestamp(2), rs.getLong(3), rs.getLong(4)},
                id);
        Object[] row = rows.get(0);
        String current = (String) row[0];
        Timestamp expires = (Timestamp) row[1];
        if (!"PENDING".equals(current)) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "该邀约已处理");
        }
        if (expires != null && expires.toLocalDateTime().isBefore(LocalDateTime.now())) {
            jdbcTemplate.update("UPDATE invitation SET status='EXPIRED' WHERE id=?", id);
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "邀约已过期");
        }
        jdbcTemplate.update("UPDATE invitation SET status=?, responded_at=NOW() WHERE id=?", status, id);

        Long recruiterId = (Long) row[2];
        jdbcTemplate.update(
                "INSERT INTO sys_notification(user_id, type, title, content, biz_type, biz_id) "
                        + "VALUES(?,?,?,?,?,?)",
                recruiterId, notifyType, notifyTitle, "邀约状态已更新", "INVITATION", id);
    }
}