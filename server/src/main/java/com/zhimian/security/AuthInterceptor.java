package com.zhimian.security;

import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.user.entity.SysUser;
import com.zhimian.user.mapper.SysUserMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final SysUserMapper userMapper;

    public AuthInterceptor(JwtUtil jwtUtil, SysUserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }

        String token = header.substring(7).trim();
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

        UserContext.set(new CurrentUser(user.getId(), user.getUsername(), user.getRole()));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}