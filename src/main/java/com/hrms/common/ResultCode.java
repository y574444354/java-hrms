package com.hrms.common;

/**
 * 业务应答码。
 *
 * <p><b>这是跨端契约，不是 HTTP 状态码。</b>前端 64 个页面与 e2e 测试都按
 * {@code status == 2000} 判定成功，与 go 版共用同一套页面，禁止新增或修改。
 */
public final class ResultCode {

    /** 成功。 */
    public static final int SUCCESS = 2000;

    /** 登录校验失败（唯一同时返回 HTTP 401 的场景）。 */
    public static final int LOGIN_FAIL = 2001;

    /** 查询失败。 */
    public static final int QUERY_FAIL = 5000;

    /** 参数绑定失败。 */
    public static final int BIND_FAIL = 5001;

    /** 业务处理失败。 */
    public static final int BIZ_FAIL = 5002;

    private ResultCode() {
    }
}
