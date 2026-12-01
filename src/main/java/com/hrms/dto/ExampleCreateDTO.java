package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;



/** 新增考试入参，与 go 版 model.ExampleCreateDTO 一致。 */
public class ExampleCreateDTO {

    private String name;

    private String date;

    private String describe;

    private Long limit;

    private String content;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getDescribe() { return describe; }
    public void setDescribe(String describe) { this.describe = describe; }
    public Long getLimit() { return limit; }
    public void setLimit(Long limit) { this.limit = limit; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
