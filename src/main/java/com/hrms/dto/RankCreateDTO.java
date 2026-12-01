package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

/** 新增职级入参，与 go 版 model.RankCreateDTO 一致。 */
public class RankCreateDTO {

    @NotBlank(message = "rank_name 不能为空")
    @JsonProperty("rank_name")
    private String rankName;

    public String getRankName() { return rankName; }
    public void setRankName(String rankName) { this.rankName = rankName; }
}
