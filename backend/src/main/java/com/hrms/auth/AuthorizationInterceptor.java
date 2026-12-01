package com.hrms.auth;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import com.hrms.config.TenantContext;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 接口级鉴权：按 {@link RouteRules} 找到（资源，动作），再查 {@link PermissionMatrix}。
 *
 * <p>没登记的接口默认拒绝，新增接口忘了登记不会「悄悄放行」。
 * 拒绝时返回 HTTP 403 + {status:403, message}，和 401 一样走 HTTP 状态码，不占业务码。
 */
@Component
public class AuthorizationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        String path = request.getRequestURI();
        if (TenantContext.isPublic(path)) {
            return true;
        }
        String role = TenantContext.role();
        if (role == null) {
            deny(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return false;
        }
        HttpMethod method = HttpMethod.valueOf(request.getMethod());
        RouteRule rule = RouteRules.find(method, path);
        if (rule == null) {
            deny(response, HttpServletResponse.SC_FORBIDDEN, "接口未登记权限，默认拒绝：" + method + " " + path);
            return false;
        }
        if (!PermissionMatrix.allows(role, rule.model(), rule.action())) {
            deny(response, HttpServletResponse.SC_FORBIDDEN,
                    "没有权限：" + rule.model().label + " · " + rule.action().label);
            return false;
        }
        return true;
    }

    private void deny(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message + "\"}");
    }
}
