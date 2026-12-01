package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

/** 新增员工入参，字段名与 go 版 model.StaffCreateDTO 一致。 */
public class StaffCreateDTO {

    @NotBlank(message = "staff_name 不能为空")
    @JsonProperty("staff_name")
    private String staffName;

    @JsonProperty("leader_staff_id")
    private String leaderStaffId;

    @NotBlank(message = "birthday_str 不能为空")
    @JsonProperty("birthday_str")
    private String birthdayStr;

    @NotBlank(message = "identity_num 不能为空")
    @JsonProperty("identity_num")
    private String identityNum;

    @NotBlank(message = "sex_str 不能为空")
    @JsonProperty("sex_str")
    private String sexStr;

    @NotBlank(message = "nation 不能为空")
    private String nation;

    @NotBlank(message = "school 不能为空")
    private String school;

    @NotBlank(message = "major 不能为空")
    private String major;

    @NotBlank(message = "edu_level 不能为空")
    @JsonProperty("edu_level")
    private String eduLevel;

    @JsonProperty("base_salary")
    private Long baseSalary;

    @NotBlank(message = "card_num 不能为空")
    @JsonProperty("card_num")
    private String cardNum;

    @NotBlank(message = "rank_id 不能为空")
    @JsonProperty("rank_id")
    private String rankId;

    @NotBlank(message = "dep_id 不能为空")
    @JsonProperty("dep_id")
    private String depId;

    @NotBlank(message = "email 不能为空")
    private String email;

    @JsonProperty("phone")
    private Long phone;

    @NotBlank(message = "entry_date_str 不能为空")
    @JsonProperty("entry_date_str")
    private String entryDateStr;

    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }
    public String getLeaderStaffId() { return leaderStaffId; }
    public void setLeaderStaffId(String leaderStaffId) { this.leaderStaffId = leaderStaffId; }
    public String getBirthdayStr() { return birthdayStr; }
    public void setBirthdayStr(String birthdayStr) { this.birthdayStr = birthdayStr; }
    public String getIdentityNum() { return identityNum; }
    public void setIdentityNum(String identityNum) { this.identityNum = identityNum; }
    public String getSexStr() { return sexStr; }
    public void setSexStr(String sexStr) { this.sexStr = sexStr; }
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
