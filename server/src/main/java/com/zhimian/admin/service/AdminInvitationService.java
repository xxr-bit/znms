package com.zhimian.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhimian.admin.dto.AdminInvitationVO;
import com.zhimian.admin.dto.InvitationCreateRequest;
import com.zhimian.admin.entity.Invitation;
import com.zhimian.admin.mapper.InvitationMapper;
import com.zhimian.admin.support.AdminAuth;
import com.zhimian.common.BizException;
import com.zhimian.common.ConfigService;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.PageVO;
import com.zhimian.common.QuotaService;
import com.zhimian.job.entity.Job;
import com.zhimian.job.mapper.JobMapper;
import com.zhimian.resume.entity.Resume;
import com.zhimian.resume.entity.ResumeBasic;
import com.zhimian.resume.mapper.ResumeBasicMapper;
import com.zhimian.resume.mapper.ResumeMapper;
import com.zhimian.user.entity.SysUser;
import com.zhimian.user.mapper.SysUserMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminInvitationService {

    private final AdminAuth adminAuth;
    private final InvitationMapper invitationMapper;
    private final JobMapper jobMapper;
    private final SysUserMapper userMapper;
    private final ResumeMapper resumeMapper;
    private final ResumeBasicMapper resumeBasicMapper;
    private final QuotaService quotaService;
    private final ConfigService configService;
    private final JdbcTemplate jdbcTemplate;

    public AdminInvitationService(AdminAuth adminAuth, InvitationMapper invitationMapper,
                                  JobMapper jobMapper, SysUserMapper userMapper,
                                  ResumeMapper resumeMapper, ResumeBasicMapper resumeBasicMapper,
                                  QuotaService quotaService, ConfigService configService,
                                  JdbcTemplate jdbcTemplate) {
        this.adminAuth = adminAuth;
        this.invitationMapper = invitationMapper;
        this.jobMapper = jobMapper;
        this.userMapper = userMapper;
        this.resumeMapper = resumeMapper;
        this.resumeBasicMapper = resumeBasicMapper;
        this.quotaService = quotaService;
        this.configService = configService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public AdminInvitationVO create(InvitationCreateRequest req) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        if (req.getSeekerId() == null || req.getJobId() == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, "请选择候选人和职位");
        }
        Job job = jobMapper.selectById(req.getJobId());
        if (job == null || job.getDeletedAt() != null || !ctx.companyId().equals(job.getCompanyId())) {
            throw new BizException(ErrorCode.NOT_FOUND, "职位不存在");
        }
        if (!"ONLINE".equals(job.getStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "职位未在招，不能发起邀约");
        }
        SysUser seeker = userMapper.selectById(req.getSeekerId());
        if (seeker == null || seeker.getDeletedAt() != null || !"SEEKER".equals(seeker.getRole())) {
            throw new BizException(ErrorCode.NOT_FOUND, "候选人不存在");
        }

        Long pending = invitationMapper.selectCount(new LambdaQueryWrapper<Invitation>()
                .eq(Invitation::getJobId, req.getJobId())
                .eq(Invitation::getSeekerId, req.getSeekerId())
                .eq(Invitation::getStatus, "PENDING"));
        if (pending != null && pending > 0) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "该候选人已有一条待回应邀约");
        }

        int limit = configService.getInt("quota.invitation.daily", 20);
        quotaService.consume(ctx.userId(), "INVITATION", limit);

        Invitation inv = new Invitation();
        inv.setJobId(req.getJobId());
        inv.setCompanyId(ctx.companyId());
        inv.setRecruiterId(ctx.userId());
        inv.setSeekerId(req.getSeekerId());
        inv.setMessage(req.getMessage());
        inv.setExpectedTime(req.getExpectedTime());
        inv.setStatus("PENDING");
        inv.setExpiresAt(LocalDateTime.now().plusDays(7));
        invitationMapper.insert(inv);

        // 若该候选人对该职位有投递记录，状态置为 INVITED
        jdbcTemplate.update(
                "UPDATE job_application SET status='INVITED' WHERE job_id=? AND seeker_id=? AND status IN ('SUBMITTED','VIEWED')",
                req.getJobId(), req.getSeekerId());

        jdbcTemplate.update(
                "INSERT INTO sys_notification(user_id, type, title, content, biz_type, biz_id) "
                        + "VALUES(?,?,?,?,?,?)",
                req.getSeekerId(), "INVITATION_RECEIVED", "收到面试邀约",
                "有企业向你发起了「" + job.getTitle() + "」的邀约", "INVITATION", inv.getId());

        // 回查数据库默认值（created_at / updated_at / granted 等）
        Invitation saved = invitationMapper.selectById(inv.getId());
        return toVO(saved == null ? inv : saved);
    }

    public PageVO<AdminInvitationVO> list(String status, Long jobId, int pageNo, int size) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        // 惰性过期
        jdbcTemplate.update(
                "UPDATE invitation SET status='EXPIRED' WHERE company_id=? AND status='PENDING' AND expires_at < NOW()",
                ctx.companyId());

        LambdaQueryWrapper<Invitation> qw = new LambdaQueryWrapper<Invitation>()
                .eq(Invitation::getCompanyId, ctx.companyId())
                .orderByDesc(Invitation::getCreatedAt);
        if (status != null && !status.isBlank()) {
            qw.eq(Invitation::getStatus, status.trim());
        }
        if (jobId != null) {
            qw.eq(Invitation::getJobId, jobId);
        }
        Page<Invitation> page = invitationMapper.selectPage(new Page<>(pageNo, size), qw);
        List<AdminInvitationVO> list = new ArrayList<>();
        for (Invitation inv : page.getRecords()) {
            list.add(toVO(inv));
        }
        return PageVO.of(list, page.getTotal(), pageNo, size);
    }

    @Transactional
    public void cancel(Long id) {
        AdminAuth.RecruiterContext ctx = adminAuth.requireRecruiter();
        Invitation inv = invitationMapper.selectById(id);
        if (inv == null || !ctx.companyId().equals(inv.getCompanyId())) {
            throw new BizException(ErrorCode.NOT_FOUND, "邀约不存在");
        }
        if (!"PENDING".equals(inv.getStatus())) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "仅待回应的邀约可以撤销");
        }
        invitationMapper.update(null, new LambdaUpdateWrapper<Invitation>()
                .eq(Invitation::getId, id)
                .set(Invitation::getStatus, "CANCELLED"));
    }

    private AdminInvitationVO toVO(Invitation inv) {
        AdminInvitationVO vo = new AdminInvitationVO();
        vo.setId(inv.getId());
        vo.setSeekerId(inv.getSeekerId());
        vo.setSeekerName(seekerName(inv.getSeekerId()));
        vo.setJobId(inv.getJobId());
        Job job = jobMapper.selectById(inv.getJobId());
        vo.setJobTitle(job == null ? null : job.getTitle());
        vo.setMessage(inv.getMessage());
        vo.setStatus(inv.getStatus());
        vo.setExpectedTime(inv.getExpectedTime());
        vo.setExpiresAt(inv.getExpiresAt());
        vo.setCreatedAt(inv.getCreatedAt());
        return vo;
    }

    private String seekerName(Long seekerId) {
        Resume resume = resumeMapper.selectOne(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getUserId, seekerId)
                .isNull(Resume::getDeletedAt)
                .eq(Resume::getParseStatus, "SUCCESS")
                .orderByDesc(Resume::getIsDefault)
                .orderByDesc(Resume::getUpdatedAt)
                .last("LIMIT 1"));
        String name = null;
        if (resume != null) {
            ResumeBasic basic = resumeBasicMapper.selectById(resume.getId());
            name = basic == null ? null : basic.getFullName();
        }
        if (name == null || name.isBlank()) {
            return "匿名";
        }
        return name.charAt(0) + "*";
    }
}