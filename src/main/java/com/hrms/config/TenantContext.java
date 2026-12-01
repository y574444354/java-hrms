package com.hrms.config;

/**
 * 当前请求的分公司（租户）上下文。
 *
 * <p>由 {@link TenantFilter} 从 cookie 写入、在 finally 里清理。业务代码只读，不许自己 set。
 */
public final class TenantContext {

    private static final ThreadLocal<String> BRANCH = new ThreadLocal<>();

    private TenantContext() {
    }

    /** 当前分公司 ID，如 C001；未登录时为 null。 */
    public static String current() {
        return BRANCH.get();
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

    /** 仅供过滤器调用。 */
    static void clear() {
        BRANCH.remove();
    }
}
