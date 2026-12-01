package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

/** salary 表，与 go 版 model.Salary 对应。 */
@TableName("salary")
public class Salary {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String salaryId;

    private String staffId;

    private String staffName;

    private Long base;

    private Long subsidy;

    private Long bonus;

    private Long commission;

    private Long other;

    private Long fund;

    private LocalDate deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSalaryId() { return salaryId; }
    public void setSalaryId(String salaryId) { this.salaryId = salaryId; }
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
    public LocalDate getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDate deletedAt) { this.deletedAt = deletedAt; }
}
