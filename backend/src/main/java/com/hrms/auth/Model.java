package com.hrms.auth;

/** 受控的资源，命名对齐 go 版 authority_detail 的 model，便于和菜单对照。 */
public enum Model {
    STAFF("员工管理"),
    DEPARTMENT("部门管理"),
    RANK("职级管理"),
    NOTIFICATION("通知管理"),
    ATTENDANCE("考勤记录"),
    ATTENDANCE_APPROVE("考勤审批"),
    SALARY("工资套账"),
    SALARY_RECORD("工资发放"),
    RECRUITMENT("招聘管理"),
    CANDIDATE("候选人管理"),
    EXAMPLE("考试管理"),
    EXAMPLE_SCORE("考试成绩"),
    EXAMPLE_SCORE_ALL("所有人的成绩"),
    PASSWORD("密码管理"),
    AUTHORITY("角色权限"),
    MESSAGE("站内消息");

    public final String label;

    Model(String label) {
        this.label = label;
    }
}
