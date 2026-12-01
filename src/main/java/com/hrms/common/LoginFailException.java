package com.hrms.common;

/** 账号或密码不对：{@link GlobalExceptionHandler} 转成 2001。 */
public class LoginFailException extends RuntimeException {

    public LoginFailException(String message) {
        super(message);
    }
}
