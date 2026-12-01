package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

/** 新增权限明细入参，与 go 版 model.AddAuthorityDetailDTO 一致。 */
public class AddAuthorityDetailDTO {

    @NotBlank(message = "user_type 不能为空")
    @JsonProperty("user_type")
    private String userType;

    @NotBlank(message = "model 不能为空")
    private String model;

    @NotBlank(message = "name 不能为空")
    private String name;

    @NotBlank(message = "authority_content 不能为空")
    @JsonProperty("authority_content")
    private String authorityContent;

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAuthorityContent() { return authorityContent; }
    public void setAuthorityContent(String authorityContent) { this.authorityContent = authorityContent; }
}
