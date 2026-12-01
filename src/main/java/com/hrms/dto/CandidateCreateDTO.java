package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;



/** 新增候选人入参，与 go 版 model.CandidateCreateDTO 一致。 */
public class CandidateCreateDTO {

    @JsonProperty("staff_id")
    private String staffId;

    private String name;

    @JsonProperty("job_name")
    private String jobName;

    @JsonProperty("edu_level")
    private String eduLevel;

    private String major;

    private String experience;

    private String describe;

    private String email;

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }
    public String getEduLevel() { return eduLevel; }
    public void setEduLevel(String eduLevel) { this.eduLevel = eduLevel; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }
    public String getDescribe() { return describe; }
    public void setDescribe(String describe) { this.describe = describe; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
