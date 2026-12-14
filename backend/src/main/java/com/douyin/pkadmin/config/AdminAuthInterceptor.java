package com.douyin.pkadmin.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** 所有后台接口都要求 X-Admin-Token；登录接口放行。 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    @Value("${admin.token:}")
    private String adminToken;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler)
        throws Exception {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) return true;
        if (req.getRequestURI().endsWith("/auth/login")) return true;

        String token = req.getHeader("X-Admin-Token");
        if (token != null && !token.isBlank() && isAuthorized(token)) return true;

        resp.setStatus(401);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"code\":401,\"message\":\"unauthorized\",\"data\":null}");
        return false;
    }

    private boolean isAuthorized(String token) {
        if (adminToken == null || adminToken.isBlank()) return false;
        return MessageDigest.isEqual(
            adminToken.getBytes(StandardCharsets.UTF_8),
            token.getBytes(StandardCharsets.UTF_8));
    }
}
