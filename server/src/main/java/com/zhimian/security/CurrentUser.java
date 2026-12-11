package com.zhimian.security;

/**
 * 当前请求的登录用户，由 AuthInterceptor 写入。
 */
public record CurrentUser(Long userId, String username, String role) {
}