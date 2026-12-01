package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

/** 新增部门入参，与 go 版 model.DepartmentCreateDTO 一致。 */
public class DepartmentCreateDTO {

    @NotBlank(message = "dep_describe 不能为空")
    @JsonProperty("dep_describe")
    private String depDescribe;

    @NotBlank(message = "dep_name 不能为空")
    @JsonProperty("dep_name")
    private String depName;

    public String getDepDescribe() { return depDescribe; }
    public void setDepDescribe(String depDescribe) { this.depDescribe = depDescribe; }
    public String getDepName() { return depName; }
    public void setDepName(String depName) { this.depName = depName; }
}
