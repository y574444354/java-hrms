package com.hrms.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/** 考试成绩表 example_score，与 go 版 model.ExampleScore 对应。 */
@TableName("example_score")
public class ExampleScore {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String exampleId;

    private String staffId;

    private String staffName;

    private String name;

    private String date;

    /** 试卷内容 JSON。 */
    private String content;

    /** 作答 JSON，键是题号。 */
    private String commit;

    private Long score;

    private LocalDate deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public Long getScore() { return score; }
    public void setScore(Long score) { this.score = score; }
    public LocalDate getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDate deletedAt) { this.deletedAt = deletedAt; }
}
