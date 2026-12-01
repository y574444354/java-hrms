package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

/** salary_record 表，与 go 版 model.SalaryRecord 对应。 */
@TableName("salary_record")
public class SalaryRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String salaryRecordId;

    private String staffId;

    private String staffName;

    private Long base;

    private Long subsidy;

    private Long bonus;

    private Long commission;

    private Long other;

    private Double pensionInsurance;

    private Double unemploymentInsurance;

    private Double medicalInsurance;

    private Double housingFund;

    private Double tax;

    private Long overtime;

    private Double total;

    private Long isPay;

    private String salaryDate;

    private LocalDate deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSalaryRecordId() { return salaryRecordId; }
    public void setSalaryRecordId(String salaryRecordId) { this.salaryRecordId = salaryRecordId; }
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
    public Double getPensionInsurance() { return pensionInsurance; }
    public void setPensionInsurance(Double pensionInsurance) { this.pensionInsurance = pensionInsurance; }
    public Double getUnemploymentInsurance() { return unemploymentInsurance; }
    public void setUnemploymentInsurance(Double unemploymentInsurance) { this.unemploymentInsurance = unemploymentInsurance; }
    public Double getMedicalInsurance() { return medicalInsurance; }
    public void setMedicalInsurance(Double medicalInsurance) { this.medicalInsurance = medicalInsurance; }
    public Double getHousingFund() { return housingFund; }
    public void setHousingFund(Double housingFund) { this.housingFund = housingFund; }
    public Double getTax() { return tax; }
    public void setTax(Double tax) { this.tax = tax; }
    public Long getOvertime() { return overtime; }
    public void setOvertime(Long overtime) { this.overtime = overtime; }
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    public Long getIsPay() { return isPay; }
    public void setIsPay(Long isPay) { this.isPay = isPay; }
    public String getSalaryDate() { return salaryDate; }
    public void setSalaryDate(String salaryDate) { this.salaryDate = salaryDate; }
    public LocalDate getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDate deletedAt) { this.deletedAt = deletedAt; }
}
