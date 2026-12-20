package com.zhimian.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zhimian.admin.support.AuditLogger;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.security.JwtUtil;
import com.zhimian.user.dto.RecruiterRegisterRequest;
import io.jsonwebtoken.Claims;
import com.zhimian.user.dto.AuthResponse;
import com.zhimian.user.dto.LoginRequest;
import com.zhimian.user.dto.RegisterRequest;
import com.zhimian.user.dto.UserVO;
import com.zhimian.user.entity.SysUser;
import com.zhimian.user.mapper.SysUserMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class AuthService {

    private static final int MAX_FAIL = 5;
    private static final int LOCK_MINUTES = 15;

    private final SysUserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final JdbcTemplate jdbcTemplate;
    private final AuditLogger auditLogger;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(SysUserMapper userMapper, JwtUtil jwtUtil, JdbcTemplate jdbcTemplate,
                       AuditLogger auditLogger) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.jdbcTemplate = jdbcTemplate;
        this.auditLogger = auditLogger;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (existsByUsername(req.getUsername())) {
            throw new BizException(ErrorCode.DUPLICATE, "用户名已存在");
        }
        if (existsByEmail(req.getEmail())) {
            throw new BizException(ErrorCode.DUPLICATE, "邮箱已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPasswordHash(encoder.encode(req.getPassword()));
        user.setRole("SEEKER");
        user.setStatus("ACTIVE");
        user.setLoginFailCount(0);
        user.setTokenVersion(1);
        userMapper.insert(user);

        // 重新查询以拿到数据库默认值（created_at 等）
        SysUser saved = userMapper.selectById(user.getId());
        return buildAuth(saved != null ? saved : user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<SysUser>()
                .isNull(SysUser::getDeletedAt)
                .and(w -> w.eq(SysUser::getUsername, req.getAccount())
                        .or()
                        .eq(SysUser::getEmail, req.getAccount()));
        SysUser user = userMapper.selectOne(qw);
        if (user == null) {
            auditLogger.login(null, req.getAccount(), "FAIL", "账号或密码错误");
            throw new BizException(ErrorCode.BAD_CREDENTIALS);
        }

        LocalDateTime now = LocalDateTime.now();
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(now)) {
            long minutes = Duration.between(now, user.getLockedUntil()).toMinutes() + 1;
            auditLogger.login(user.getId(), user.getUsername(), "FAIL", "账号已锁定");
            throw new BizException(ErrorCode.LOCKED, "账号已锁定，请 " + minutes + " 分钟后再试");
        }
        if ("BANNED".equals(user.getStatus())) {
            auditLogger.login(user.getId(), user.getUsername(), "FAIL", "账号已封禁");
            throw new BizException(ErrorCode.BANNED);
        }
        if (!encoder.matches(req.getPassword(), user.getPasswordHash())) {
            int fails = (user.getLoginFailCount() == null ? 0 : user.getLoginFailCount()) + 1;
            LambdaUpdateWrapper<SysUser> uw = new LambdaUpdateWrapper<SysUser>()
                    .eq(SysUser::getId, user.getId())
                    .set(SysUser::getLoginFailCount, fails);
            if (fails >= MAX_FAIL) {
                uw.set(SysUser::getLockedUntil, now.plusMinutes(LOCK_MINUTES));
            }
            userMapper.update(null, uw);
            auditLogger.login(user.getId(), user.getUsername(), "FAIL", "密码错误");
            throw new BizException(ErrorCode.BAD_CREDENTIALS);
        }

        userMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, user.getId())
                .set(SysUser::getLoginFailCount, 0)
                .set(SysUser::getLockedUntil, null)
                .set(SysUser::getLastLoginAt, now));

        user.setLoginFailCount(0);
        user.setLastLoginAt(now);
        auditLogger.login(user.getId(), user.getUsername(), "SUCCESS", null);
        return buildAuth(user);
    }

    /**
     * 供 SSE 等无法携带请求头的场景使用：从 token 解析并校验用户。
     */
    public Long authenticate(String token) {
        Claims claims;
        try {
            claims = jwtUtil.parse(token);
        } catch (Exception e) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        Long userId;
        Integer tokenVersion;
        try {
            userId = Long.parseLong(claims.getSubject());
            tokenVersion = claims.get("tv", Integer.class);
        } catch (Exception e) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getDeletedAt() != null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        if (!"ACTIVE".equals(user.getStatus()) && !"PENDING".equals(user.getStatus())) {
            throw new BizException(ErrorCode.BANNED);
        }
        if (tokenVersion == null || user.getTokenVersion() == null
                || !tokenVersion.equals(user.getTokenVersion())) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "登录已失效，请重新登录");
        }
        return userId;
    }

    @Transactional
    public AuthResponse registerRecruiter(RecruiterRegisterRequest req) {
        if (existsByUsername(req.getUsername())) {
            throw new BizException(ErrorCode.DUPLICATE, "用户名已存在");
        }
        if (existsByEmail(req.getEmail())) {
            throw new BizException(ErrorCode.DUPLICATE, "邮箱已存在");
        }

        Long companyExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM company WHERE name=? AND deleted_at IS NULL",
                Long.class, req.getCompanyName().trim());
        if (companyExists != null && companyExists > 0) {
            throw new BizException(ErrorCode.DUPLICATE, "企业名称已存在");
        }

        jdbcTemplate.update(
                "INSERT INTO company(name, industry, city, description, audit_status) VALUES(?,?,?,?,?)",
                req.getCompanyName().trim(), req.getIndustry(), req.getCity(),
                req.getCompanyDescription(), "PENDING");
        Long companyId = jdbcTemplate.queryForObject(
                "SELECT id FROM company WHERE name=? ORDER BY id DESC LIMIT 1",
                Long.class, req.getCompanyName().trim());

        SysUser user = new SysUser();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setRealName(req.getRealName());
        user.setPasswordHash(encoder.encode(req.getPassword()));
        user.setRole("RECRUITER");
        user.setStatus("PENDING");
        user.setLoginFailCount(0);
        user.setTokenVersion(1);
        userMapper.insert(user);

        jdbcTemplate.update(
                "INSERT INTO recruiter_profile(user_id, company_id, real_name, position_title, phone) "
                        + "VALUES(?,?,?,?,?)",
                user.getId(), companyId, req.getRealName(), "HR", req.getPhone());

        SysUser saved = userMapper.selectById(user.getId());
        return buildAuth(saved != null ? saved : user);
    }

    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getDeletedAt() != null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        if (!encoder.matches(oldPassword, user.getPasswordHash())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "原密码错误");
        }
        if (oldPassword.equals(newPassword)) {
            throw new BizException(ErrorCode.STATE_NOT_ALLOWED, "新密码不能与原密码相同");
        }
        userMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getPasswordHash, encoder.encode(newPassword))
                .setSql("token_version = token_version + 1"));
    }

    public UserVO me(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getDeletedAt() != null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return UserVO.of(user, true);
    }

    private AuthResponse buildAuth(SysUser user) {
        String token = jwtUtil.generate(user.getId(), user.getRole(), user.getTokenVersion());
        AuthResponse resp = new AuthResponse();
        resp.setToken(token);
        resp.setExpiresAt(LocalDateTime.now().plusHours(jwtUtil.getExpireHours()));
        resp.setUser(UserVO.of(user, true));
        return resp;
    }

    private boolean existsByUsername(String username) {
        return userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .isNull(SysUser::getDeletedAt)) > 0;
    }

    private boolean existsByEmail(String email) {
        return userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getEmail, email)
                .isNull(SysUser::getDeletedAt)) > 0;
    }
}