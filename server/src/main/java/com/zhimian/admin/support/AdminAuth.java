package com.zhimian.admin.support;

import com.zhimian.admin.entity.RecruiterProfile;
import com.zhimian.admin.mapper.RecruiterProfileMapper;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.job.entity.Company;
import com.zhimian.job.mapper.CompanyMapper;
import com.zhimian.security.UserContext;
import org.springframework.stereotype.Component;

/**
 * 管理端权限与上下文：角色校验、招聘方所属企业、企业审核状态。
 */
@Component
public class AdminAuth {

    private final RecruiterProfileMapper recruiterProfileMapper;
    private final CompanyMapper companyMapper;

    public AdminAuth(RecruiterProfileMapper recruiterProfileMapper, CompanyMapper companyMapper) {
        this.recruiterProfileMapper = recruiterProfileMapper;
        this.companyMapper = companyMapper;
    }

    public void requireAdmin() {
        if (!"ADMIN".equals(UserContext.requireRole())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
    }

    public Long currentUserId() {
        return UserContext.requireUserId();
    }

    /**
     * 招聘方上下文：必须已审核通过，否则 1014。
     */
    public RecruiterContext requireRecruiter() {
        String role = UserContext.requireRole();
        if (!"RECRUITER".equals(role)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        Long userId = UserContext.requireUserId();
        RecruiterProfile profile = recruiterProfileMapper.selectById(userId);
        if (profile == null || profile.getCompanyId() == null) {
            throw new BizException(ErrorCode.COMPANY_NOT_APPROVED, "尚未绑定企业");
        }
        Company company = companyMapper.selectById(profile.getCompanyId());
        if (company == null || company.getDeletedAt() != null) {
            throw new BizException(ErrorCode.NOT_FOUND, "企业不存在");
        }
        if (!"APPROVED".equals(company.getAuditStatus())) {
            throw new BizException(ErrorCode.COMPANY_NOT_APPROVED);
        }
        return new RecruiterContext(userId, company.getId(), company);
    }

    /**
     * 只要求是招聘方，不要求审核通过（用于查看企业资料）。
     */
    public RecruiterContext requireRecruiterProfile() {
        String role = UserContext.requireRole();
        if (!"RECRUITER".equals(role)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        Long userId = UserContext.requireUserId();
        RecruiterProfile profile = recruiterProfileMapper.selectById(userId);
        if (profile == null || profile.getCompanyId() == null) {
            throw new BizException(ErrorCode.COMPANY_NOT_APPROVED, "尚未绑定企业");
        }
        Company company = companyMapper.selectById(profile.getCompanyId());
        if (company == null || company.getDeletedAt() != null) {
            throw new BizException(ErrorCode.NOT_FOUND, "企业不存在");
        }
        return new RecruiterContext(userId, company.getId(), company);
    }

    public record RecruiterContext(Long userId, Long companyId, Company company) {
    }
}