package com.hrms.entity;

/**
 * 员工列表出参，对应 go 版 model.StaffVO：员工字段 + 部门名 + 职级名 + 角色名。
 *
 * <p>字段与 Staff 平铺，保持 JSON 结构一致。
 */
public class StaffVO extends Staff {

    private String depName;

    private String rankName;

    private String userTypeName;

    public String getDepName() { return depName; }
    public void setDepName(String depName) { this.depName = depName; }
    public String getRankName() { return rankName; }
    public void setRankName(String rankName) { this.rankName = rankName; }
    public String getUserTypeName() { return userTypeName; }
    public void setUserTypeName(String userTypeName) { this.userTypeName = userTypeName; }
}
