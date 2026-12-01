package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

/** 编辑招聘入参，与 go 版 model.RecruitmentEditDTO 一致。 */
public class RecruitmentEditDTO {

    @NotNull(message = "id 不能为空")
    private Long id;

    @JsonProperty("job_name")
    @NotBlank(message = "job_name 不能为空")
    private String jobName;

    @JsonProperty("job_type")
    @NotBlank(message = "job_type 不能为空")
    private String jobType;

    @JsonProperty("base_location")
    @NotBlank(message = "base_location 不能为空")
    private String baseLocation;

    @JsonProperty("base_salary")
    @NotBlank(message = "base_salary 不能为空")
    private String baseSalary;

    @JsonProperty("edu_level")
    @NotBlank(message = "edu_level 不能为空")
    private String eduLevel;

    @NotBlank(message = "experience 不能为空")
    private String experience;

    @NotBlank(message = "describe 不能为空")
    private String describe;

    @NotBlank(message = "email 不能为空")
    private String email;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }
    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public String getBaseLocation() { return baseLocation; }
    public void setBaseLocation(String baseLocation) { this.baseLocation = baseLocation; }
    public String getBaseSalary() { return baseSalary; }
    public void setBaseSalary(String baseSalary) { this.baseSalary = baseSalary; }
    public String getEduLevel() { return eduLevel; }
    public void setEduLevel(String eduLevel) { this.eduLevel = eduLevel; }
    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }
    public String getDescribe() { return describe; }
    public void setDescribe(String describe) { this.describe = describe; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
