package com.hrms.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 从 cookie 解析分公司并写入 {@link TenantContext}；没有合法 cookie 直接 401。
 *
 * <p>cookie 格式与 go 版相同：{@code 角色_工号_分公司ID_姓名(base64)}。
 * 之前这里是「解析失败也放行」，等于未登录能读默认库——与 go 版 resource.HrmsDB(c)
 * 的行为不一致，也是越权漏洞。现在只有白名单路径可以不登录。
 */
@Component
public class TenantFilter extends OncePerRequestFilter {

    private static final String COOKIE = "user_cookie";

    /** 不要求登录的路径（与 go 版一致：登录/登出、健康检查、分公司列表走默认库）。 */
    private static final Set<String> PUBLIC = Set.of(
            "/account/login",
            "/account/quit",
            "/ping",
            "/company/query");

    private final TenantDataSources tenantDataSources;

    public TenantFilter(TenantDataSources tenantDataSources) {
        this.tenantDataSources = tenantDataSources;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String branch = branchFrom(request);
        if (branch == null || !tenantDataSources.all().containsKey("hrms_" + branch)) {
            if (PUBLIC.contains(request.getRequestURI())) {
                chain.doFilter(request, response);
                return;
            }
            unauthorized(response);
            return;
        }

        try {
            TenantContext.set(branch);
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private void unauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":401,\"message\":\"Unauthorized\"}");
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
