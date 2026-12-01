package com.hrms.config;

import java.util.Set;

/**
 * 当前请求的身份上下文：分公司、角色、工号。
 *
 * <p>由 {@link TenantFilter} 从 cookie + 账号表写入、在 finally 里清理。业务代码只读，不许自己 set。
 */
public final class TenantContext {

    /** 不要求登录的路径（与 go 版一致：登录/登出、健康检查、分公司列表走默认库）。 */
    private static final Set<String> PUBLIC = Set.of(
            "/account/login",
            "/account/quit",
            "/ping",
            "/company/query");

    private static final ThreadLocal<String> BRANCH = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();
    private static final ThreadLocal<String> STAFF = new ThreadLocal<>();

    private TenantContext() {
    }

    /** 当前分公司 ID，如 C001；未登录时为 null。 */
    public static String current() {
        return BRANCH.get();
    }

    /** 当前角色（supersys / sys / normal），来自账号表而不是 cookie，未登录为 null。 */
    public static String role() {
        return ROLE.get();
    }

    /** 当前工号，未登录为 null。 */
    public static String staffId() {
        return STAFF.get();
    }

    /** 这条路径要不要登录。 */
    public static boolean isPublic(String path) {
        return PUBLIC.contains(path);
    }

    /**
     * 写入当前请求的分公司。
     *
     * <p>只有两处可以调用：{@link TenantFilter}（来自 cookie）和
     * {@code AccountService.login}（登录时还没有 cookie）。其余代码禁止。
     */
    public static void set(String branchId) {
        BRANCH.set(branchId);
    }

    /** 写入当前请求的角色和工号。只有 TenantFilter 可以调用。 */
    static void identity(String role, String staffId) {
        ROLE.set(role);
        STAFF.set(staffId);
    }

    /** 仅供过滤器调用。 */
    static void clear() {
        BRANCH.remove();
        ROLE.remove();
        STAFF.remove();
    }
}
