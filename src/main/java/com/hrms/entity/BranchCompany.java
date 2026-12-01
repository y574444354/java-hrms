package com.hrms.entity;

/** 分公司表 branch_company，与 go 版 model.BranchCompany 对应。 */
public class BranchCompany {

    private Long id;

    private String branchId;

    private String name;

    private String desc;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBranchId() { return branchId; }
    public void setBranchId(String branchId) { this.branchId = branchId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDesc() { return desc; }
    public void setDesc(String desc) { this.desc = desc; }
}
