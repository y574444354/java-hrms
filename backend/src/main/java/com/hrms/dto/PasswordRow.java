package com.hrms.dto;

/** 密码列表行：账号 + 员工姓名（go 版 model.PasswordQueryVO）。 */
public class PasswordRow {

    private Long id;

    private String staffId;

    private String staffName;

    /** 数据库里存的是 MD5 摘要，不是明文。 */
    private String password;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
