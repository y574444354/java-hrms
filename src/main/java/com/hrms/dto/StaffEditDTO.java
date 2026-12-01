package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

/** 编辑员工入参，字段名与 go 版 model.StaffEditDTO 一致；只有 staff_id 必填。 */
public class StaffEditDTO {

    @NotBlank(message = "staff_id 不能为空")
    @JsonProperty("staff_id")
    private String staffId;

    @JsonProperty("leader_staff_id")
    private String leaderStaffId;

    @JsonProperty("staff_name")
    private String staffName;

    @JsonProperty("birthday_str")
    private String birthdayStr;

    @JsonProperty("identity_num")
    private String identityNum;

    @JsonProperty("sex_str")
    private String sexStr;

    private Long sex;

    private String nation;

    private String school;

    private String major;

    @JsonProperty("edu_level")
    private String eduLevel;

    @JsonProperty("base_salary")
    private Long baseSalary;

    @JsonProperty("card_num")
    private String cardNum;

    @JsonProperty("rank_id")
    private String rankId;

    @JsonProperty("dep_id")
    private String depId;

    private String email;

    private Long phone;

    @JsonProperty("entry_date_str")
    private String entryDateStr;

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public String getLeaderStaffId() { return leaderStaffId; }
    public void setLeaderStaffId(String leaderStaffId) { this.leaderStaffId = leaderStaffId; }
    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }
    public String getBirthdayStr() { return birthdayStr; }
    public void setBirthdayStr(String birthdayStr) { this.birthdayStr = birthdayStr; }
    public String getIdentityNum() { return identityNum; }
    public void setIdentityNum(String identityNum) { this.identityNum = identityNum; }
    public String getSexStr() { return sexStr; }
    public void setSexStr(String sexStr) { this.sexStr = sexStr; }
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
    public String getEntryDateStr() { return entryDateStr; }
    public void setEntryDateStr(String entryDateStr) { this.entryDateStr = entryDateStr; }
}
