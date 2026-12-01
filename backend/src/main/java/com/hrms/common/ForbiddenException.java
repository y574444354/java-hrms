package com.hrms.common;

/** 有登录态但没权限（角色不够，或动了别人的数据）。HTTP 403。 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
