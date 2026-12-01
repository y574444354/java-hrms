package com.hrms.dto;

import jakarta.validation.constraints.NotBlank;

/** 重置密码入参，与 go 版 model.PasswordEditDTO 一致。 */
public class PasswordEditDTO {

    @NotBlank(message = "staff_id 不能为空")
    private String staffId;

    @NotBlank(message = "password 不能为空")
    private String password;

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
