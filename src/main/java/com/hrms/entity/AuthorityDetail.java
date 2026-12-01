package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/** 权限明细表 authority_detail，与 go 版 model.AuthorityDetail 对应。 */
@TableName("authority_detail")
public class AuthorityDetail {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String userType;

    private String model;

    private String name;

    /** 动作集合，以 | 分隔，如 create|query|update|delete|excel_add。 */
    private String authorityContent;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAuthorityContent() { return authorityContent; }
    public void setAuthorityContent(String authorityContent) { this.authorityContent = authorityContent; }
}
