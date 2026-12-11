package com.zhimian.admin.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zhimian.admin.support.AdminAuth;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.job.entity.Company;
import com.zhimian.job.mapper.CompanyMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AdminCompanyService {

    private final AdminAuth adminAuth;
    private final CompanyMapper companyMapper;
    private final JdbcTemplate jdbcTemplate;

    public AdminCompanyService(AdminAuth adminAuth, CompanyMapper companyMapper,
                               JdbcTemplate jdbcTemplate) {
        this.adminAuth = adminAuth;
        this.companyMapper = companyMapper;
        this.jdbcTemplate = jdbcTemplate;
    }

    public Company getCompany() {
        return adminAuth.requireRecruiterProfile().company();
    }

    public Company updateCompany(Map<String, String> body) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiterProfile();
        Company company = ctx.company();
        boolean approved = "APPROVED".equals(company.getAuditStatus());

        LambdaUpdateWrapper<Company> uw = new LambdaUpdateWrapper<Company>()
                .eq(Company::getId, company.getId());

        String name = trimToNull(body.get("name"));
        if (name != null) {
            uw.set(Company::getName, name);
        }
        String industry = trimToNull(body.get("industry"));
        String scale = trimToNull(body.get("scale"));
        String city = trimToNull(body.get("city"));
        String description = trimToNull(body.get("description"));
        boolean hasOther = industry != null || scale != null || city != null || description != null;
        if (hasOther && !approved) {
            throw new BizException(ErrorCode.COMPANY_NOT_APPROVED, "审核通过前只能修改企业名称");
        }
        if (approved) {
            setIfPresent(uw, Company::getIndustry, industry);
            setIfPresent(uw, Company::getScale, scale);
            setIfPresent(uw, Company::getCity, city);
            setIfPresent(uw, Company::getDescription, description);
        }
        companyMapper.update(null, uw);
        return companyMapper.selectById(company.getId());
    }

    public Map<String, Object> dashboard() {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        Long companyId = ctx.companyId();

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("candidateCount", queryLong(
                "SELECT COUNT(DISTINCT p.user_id) FROM seeker_privacy p "
                        + "JOIN resume r ON r.user_id = p.user_id AND r.deleted_at IS NULL AND r.parse_status='SUCCESS' "
                        + "WHERE p.resume_public = 1"));
        m.put("onlineJobCount", queryLong(
                "SELECT COUNT(*) FROM job WHERE company_id=? AND status='ONLINE' AND deleted_at IS NULL", companyId));
        m.put("applicationCount", queryLong(
                "SELECT COUNT(*) FROM job_application a JOIN job j ON j.id=a.job_id "
                        + "WHERE j.company_id=? AND j.deleted_at IS NULL", companyId));
        m.put("invitationCount", queryLong(
                "SELECT COUNT(*) FROM invitation WHERE company_id=?", companyId));
        m.put("acceptedInvitationCount", queryLong(
                "SELECT COUNT(*) FROM invitation WHERE company_id=? AND status='ACCEPTED'", companyId));
        return m;
    }

    private Long queryLong(String sql, Object... args) {
        Long v = jdbcTemplate.queryForObject(sql, Long.class, args);
        return v == null ? 0L : v;
    }

    private void setIfPresent(LambdaUpdateWrapper<Company> uw,
                              com.baomidou.mybatisplus.core.toolkit.support.SFunction<Company, ?> column,
                              String value) {
        if (value != null) {
            uw.set(column, value);
        }
    }

    private String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}