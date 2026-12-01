package com.hrms.common;

/** 分公司库不存在或不可用：{@link GlobalExceptionHandler} 转成 5000。 */
public class QueryFailException extends RuntimeException {

    public QueryFailException(String message) {
        super(message);
    }
}
