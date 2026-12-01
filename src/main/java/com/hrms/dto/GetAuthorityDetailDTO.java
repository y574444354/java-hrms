package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

/** 按角色 + 页面查权限，与 go 版 model.GetAuthorityDetailDTO 一致。 */
public class GetAuthorityDetailDTO {

    @NotBlank(message = "user_type 不能为空")
    @JsonProperty("user_type")
    private String userType;

    @NotBlank(message = "model 不能为空")
    private String model;

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
}
