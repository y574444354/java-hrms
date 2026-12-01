package com.hrms.auth;

/** 对资源的动作。 */
public enum Action {
    CREATE("新增"),
    UPDATE("修改"),
    DELETE("删除"),
    QUERY("查询"),
    PAY("发放"),
    IMPORT("导入");

    public final String label;

    Action(String label) {
        this.label = label;
    }
}
