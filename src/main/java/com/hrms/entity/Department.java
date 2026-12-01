package com.hrms.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/** 部门表 department，与 go 版 model.Department 对应。 */
@TableName("department")
public class Department {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String depId;

    private String depDescribe;

    private String depName;

    /** 软删除时间，与 go 版 gorm.DeletedAt 对应。 */
    private LocalDate deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDepId() { return depId; }
    public void setDepId(String depId) { this.depId = depId; }
    public String getDepDescribe() { return depDescribe; }
    public void setDepDescribe(String depDescribe) { this.depDescribe = depDescribe; }
    public String getDepName() { return depName; }
    public void setDepName(String depName) { this.depName = depName; }
    public LocalDate getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDate deletedAt) { this.deletedAt = deletedAt; }
}
