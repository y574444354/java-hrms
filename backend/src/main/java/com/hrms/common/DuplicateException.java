package com.hrms.common;

/** 名称重复：{@link GlobalExceptionHandler} 转成 2001，消息放在 msg 字段（与 go 版一致）。 */
public class DuplicateException extends RuntimeException {

    public DuplicateException(String message) {
        super(message);
    }
}
