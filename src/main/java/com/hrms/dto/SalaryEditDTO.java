package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;

/** 编辑薪资套账入参，与 go 版 model.SalaryEditDTO 一致。 */
public class SalaryEditDTO {

    @NotNull(message = "id 不能为空")
    private Long id;

    @JsonProperty("staff_id")
    private String staffId;

    @JsonProperty("staff_name")
    private String staffName;

    private Long base;

    private Long subsidy;

    private Long bonus;

    private Long commission;

    private Long other;

    private Long fund;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }
    public Long getBase() { return base; }
    public void setBase(Long base) { this.base = base; }
    public Long getSubsidy() { return subsidy; }
    public void setSubsidy(Long subsidy) { this.subsidy = subsidy; }
    public Long getBonus() { return bonus; }
    public void setBonus(Long bonus) { this.bonus = bonus; }
    public Long getCommission() { return commission; }
    public void setCommission(Long commission) { this.commission = commission; }
    public Long getOther() { return other; }
    public void setOther(Long other) { this.other = other; }
    public Long getFund() { return fund; }
    public void setFund(Long fund) { this.fund = fund; }
}
