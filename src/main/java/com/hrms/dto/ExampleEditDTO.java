package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;

/** 编辑考试入参，与 go 版 model.ExampleEditDTO 一致。 */
public class ExampleEditDTO {

    @NotNull(message = "id 不能为空")
    private Long id;

    private String name;

    private String date;

    private String describe;

    private Long limit;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getDescribe() { return describe; }
    public void setDescribe(String describe) { this.describe = describe; }
    public Long getLimit() { return limit; }
    public void setLimit(Long limit) { this.limit = limit; }
}
