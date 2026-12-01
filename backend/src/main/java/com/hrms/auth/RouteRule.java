package com.hrms.auth;

import org.springframework.http.HttpMethod;

/**
 * 一条接口规则：方法 + 路径模式 → 需要的（资源，动作）。
 *
 * @param method      HTTP 方法
 * @param pattern     Ant 风格路径，如 /staff/del/*
 * @param model       资源
 * @param action      动作
 */
public record RouteRule(HttpMethod method, String pattern, Model model, Action action) {
}
