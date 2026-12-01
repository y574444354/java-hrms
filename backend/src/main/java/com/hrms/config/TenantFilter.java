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
 * 从 cookie 解析分公司和工号，到账号表核实角色，一起写进 {@link TenantContext}；没有合法 cookie 直接 401。
 *
 * <p>cookie 格式与 go 版相同：{@code 角色_工号_分公司ID_姓名(base64)}。
 * 之前这里是「解析失败也放行」，等于未登录能读默认库——与 go 版 resource.HrmsDB(c)
 * 的行为不一致，也是越权漏洞。现在只有白名单路径可以不登录。
 *
 * <p>角色段只用来解析，不信任：真实角色由 {@link IdentityResolver} 查账号表。
 * 工号在账号表里不存在（被删了、或者 cookie 是伪造的）也按未登录处理。
 */
@Component
public class TenantFilter extends OncePerRequestFilter {

    private static final String COOKIE = "user_cookie";

    private final TenantDataSources tenantDataSources;
    private final IdentityResolver identityResolver;

    public TenantFilter(TenantDataSources tenantDataSources, IdentityResolver identityResolver) {
        this.tenantDataSources = tenantDataSources;
        this.identityResolver = identityResolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String[] identity = cookieIdentity(request);
        String branch = identity != null ? identity[2] : null;
        boolean publicPath = TenantContext.isPublic(request.getRequestURI());
        if (branch == null || !tenantDataSources.all().containsKey("hrms_" + branch)) {
            if (publicPath) {
                chain.doFilter(request, response);
                return;
            }
            unauthorized(response);
            return;
        }

        try {
            // 先定分公司，IdentityResolver 的查询才会落到这个分公司的库
            TenantContext.set(branch);
            IdentityResolver.Identity resolved = identityResolver.resolve(identity[1]);
            if (resolved == null) {
                if (publicPath) {
                    chain.doFilter(request, response);
                    return;
                }
                unauthorized(response);
                return;
            }
            TenantContext.identity(resolved.role(), resolved.staffId());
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

    /** 返回 {角色, 工号, 分公司}；cookie 缺失或不完整返回 null。 */
    private String[] cookieIdentity(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (!COOKIE.equals(cookie.getName())) {
                continue;
            }
            String[] parts = decode(cookie.getValue()).split("_");
            if (parts.length >= 3 && !parts[1].isBlank() && !parts[2].isBlank()) {
                return parts;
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
