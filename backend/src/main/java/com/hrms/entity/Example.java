package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

/** example 表，与 go 版 model.Example 对应。 */
@TableName("example")
public class Example {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String exampleId;

    private String name;

    private String describe;

    private String date;

    @TableField("`limit`")
    private Long limit;

    private String content;

    private LocalDate deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getExampleId() { return exampleId; }
    public void setExampleId(String exampleId) { this.exampleId = exampleId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescribe() { return describe; }
    public void setDescribe(String describe) { this.describe = describe; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public Long getLimit() { return limit; }
    public void setLimit(Long limit) { this.limit = limit; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDate getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDate deletedAt) { this.deletedAt = deletedAt; }
}
