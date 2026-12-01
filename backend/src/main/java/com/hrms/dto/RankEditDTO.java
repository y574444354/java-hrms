package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

/** 编辑职级入参，与 go 版 model.RankEditDTO 一致。 */
public class RankEditDTO {

    @NotBlank(message = "rank_id 不能为空")
    @JsonProperty("rank_id")
    private String rankId;

    @NotBlank(message = "rank_name 不能为空")
    @JsonProperty("rank_name")
    private String rankName;

    public String getRankId() { return rankId; }
    public void setRankId(String rankId) { this.rankId = rankId; }
    public String getRankName() { return rankName; }
    public void setRankName(String rankName) { this.rankName = rankName; }
}
