package com.hrms.common;

/**
 * 业务异常：由 service 抛出，{@link GlobalExceptionHandler} 统一转成 5002。
 *
 * <p>不要用它表达「参数不合法」——那属于绑定失败（5001）。
 */
public class BizException extends RuntimeException {

    public BizException(String message) {
        super(message);
    }

    public BizException(String message, Throwable cause) {
        super(message, cause);
    }
}
