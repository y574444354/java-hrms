package com.hrms.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 从 cookie 解析分公司并写入 {@link TenantContext}。
 *
 * <p>cookie 格式与 go 版相同：{@code 角色_工号_分公司ID_姓名(base64)}。
 * 解析失败不拦请求——是否 401 由业务决定，避免 /ping 这类接口被误伤。
 */
@Component
public class TenantFilter extends OncePerRequestFilter {

    private static final String COOKIE = "user_cookie";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try {
            String branch = branchFrom(request);
            if (branch != null) {
                TenantContext.set(branch);
            }
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private String branchFrom(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (!COOKIE.equals(cookie.getName())) {
                continue;
            }
            String value = decode(cookie.getValue());
            String[] parts = value.split("_");
            if (parts.length >= 3 && !parts[2].isBlank()) {
                return parts[2];
            }
        }
        return null;
    }

    private String decode(String raw) {
        try {
            return new String(Base64.getDecoder().decode(raw), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException notBase64) {
            return raw;
        }
    }
}
