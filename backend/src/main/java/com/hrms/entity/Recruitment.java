package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

/** recruitment 表，与 go 版 model.Recruitment 对应。 */
@TableName("recruitment")
public class Recruitment {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String recruitmentId;

    private String jobName;

    private String jobType;

    private String baseLocation;

    private String baseSalary;

    private String eduLevel;

    private String experience;

    private String describe;

    private String email;

    private LocalDate deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRecruitmentId() { return recruitmentId; }
    public void setRecruitmentId(String recruitmentId) { this.recruitmentId = recruitmentId; }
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
    public LocalDate getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDate deletedAt) { this.deletedAt = deletedAt; }
}
