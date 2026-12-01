package com.hrms.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 员工表 staff，与 go 版 model.Staff 一一对应。
 *
 * <p>go 版的软删除用 gorm.DeletedAt，这里用 {@link TableLogic} 表达同样的语义。
 */
@TableName("staff")
public class Staff {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String staffId;

    private String staffName;

    private String leaderStaffId;

    private String leaderName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthday;

    private String identityNum;

    private Long sex;

    private String nation;

    private String school;

    private String major;

    private String eduLevel;

    private Long baseSalary;

    private String cardNum;

    private String rankId;

    private String depId;

    private String email;

    private Long phone;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate entryDate;

    /** 软删除时间，与 go 版 gorm.DeletedAt 对应；由 StaffService.delete 显式写入。 */
    private LocalDate deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }
    public String getLeaderStaffId() { return leaderStaffId; }
    public void setLeaderStaffId(String leaderStaffId) { this.leaderStaffId = leaderStaffId; }
    public String getLeaderName() { return leaderName; }
    public void setLeaderName(String leaderName) { this.leaderName = leaderName; }
    public LocalDate getBirthday() { return birthday; }
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }
    public String getIdentityNum() { return identityNum; }
    public void setIdentityNum(String identityNum) { this.identityNum = identityNum; }
    public Long getSex() { return sex; }
    public void setSex(Long sex) { this.sex = sex; }
    public String getNation() { return nation; }
    public void setNation(String nation) { this.nation = nation; }
    public String getSchool() { return school; }
    public void setSchool(String school) { this.school = school; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public String getEduLevel() { return eduLevel; }
    public void setEduLevel(String eduLevel) { this.eduLevel = eduLevel; }
    public Long getBaseSalary() { return baseSalary; }
    public void setBaseSalary(Long baseSalary) { this.baseSalary = baseSalary; }
    public String getCardNum() { return cardNum; }
    public void setCardNum(String cardNum) { this.cardNum = cardNum; }
    public String getRankId() { return rankId; }
    public void setRankId(String rankId) { this.rankId = rankId; }
    public String getDepId() { return depId; }
    public void setDepId(String depId) { this.depId = depId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Long getPhone() { return phone; }
    public void setPhone(Long phone) { this.phone = phone; }
    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }
    public LocalDate getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDate deletedAt) { this.deletedAt = deletedAt; }
}
