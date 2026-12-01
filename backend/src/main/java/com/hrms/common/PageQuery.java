package com.hrms.common;

/** 列表接口的公共参数处理：关键字归一与分页偏移。 */
public final class PageQuery {

    private PageQuery() {
    }

    /** null / 空串 / "all" 都表示不过滤。 */
    public static String keyword(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        return (trimmed.isEmpty() || "all".equals(trimmed)) ? null : trimmed;
    }

    /** 未传 page 或 limit 时返回 null，表示不分页。 */
    public static Integer limit(Integer page, Integer limit) {
        return (page == null || limit == null) ? null : limit;
    }

    /** 与 {@link #limit} 配套。 */
    public static Integer offset(Integer page, Integer limit) {
        return (page == null || limit == null) ? null : (page - 1) * limit;
    }
}
