package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

/** 提交考试答案，与 go 版 model.ExampleScoreCreateDTO 一致。 */
public class ExampleScoreCreateDTO {

    @NotBlank(message = "example_id 不能为空")
    @JsonProperty("example_id")
    private String exampleId;

    @NotBlank(message = "staff_id 不能为空")
    @JsonProperty("staff_id")
    private String staffId;

    @JsonProperty("staff_name")
    private String staffName;

    private String name;

    private String date;

    /** 试卷内容（JSON 数组），用于判分。 */
    @NotBlank(message = "content 不能为空")
    private String content;

    /** 作答（JSON 对象，键是题号字符串）。 */
    @NotBlank(message = "commit 不能为空")
    private String commit;

    public String getExampleId() { return exampleId; }
    public void setExampleId(String exampleId) { this.exampleId = exampleId; }
    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCommit() { return commit; }
    public void setCommit(String commit) { this.commit = commit; }
}
