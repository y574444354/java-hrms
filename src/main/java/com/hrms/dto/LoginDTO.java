package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录入参，字段名与 go 版 model.LoginDTO 完全一致。
 */
public class LoginDTO {

    @NotBlank(message = "staff_id 不能为空")
    @JsonProperty("staff_id")
    private String staffId;

    @NotBlank(message = "user_password 不能为空")
    @JsonProperty("user_password")
    private String userPassword;

    @NotBlank(message = "branch_id 不能为空")
    @JsonProperty("branch_id")
    private String branchId;

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    public String getBranchId() {
        return branchId;
    }

    public void setBranchId(String branchId) {
        this.branchId = branchId;
    }
}
