package com.zhimian.invitation.service;

import com.zhimian.common.PageVO;
import com.zhimian.invitation.dto.InvitationVO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;

@Service
public class InvitationQueryService {

    private final JdbcTemplate jdbcTemplate;

    public InvitationQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public PageVO<InvitationVO> list(Long userId, int pageNo, int size, String status) {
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
}