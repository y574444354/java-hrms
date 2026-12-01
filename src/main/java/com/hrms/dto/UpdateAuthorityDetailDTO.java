package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** 修改权限明细分入参，与 go 版 model.UpdateAuthorityDetailDTO 一致。 */
public class UpdateAuthorityDetailDTO {

    @NotNull(message = "id 不能为空")
    private Long id;

    @NotBlank(message = "authority_content 不能为空")
    @JsonProperty("authority_content")
    private String authorityContent;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAuthorityContent() { return authorityContent; }
    public void setAuthorityContent(String authorityContent) { this.authorityContent = authorityContent; }
}
