package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;

/** 编辑考勤入参，与 go 版 model.AttendanceRecordEditDTO 一致。 */
public class AttendanceEditDTO {

    @NotNull(message = "id 不能为空")
    private Long id;

    @JsonProperty("staff_id")
    private String staffId;

    @JsonProperty("staff_name")
    private String staffName;

    private String date;

    @JsonProperty("work_days")
    private Long workDays;

    @JsonProperty("leave_days")
    private Long leaveDays;

    @JsonProperty("overtime_days")
    private Long overtimeDays;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public Long getWorkDays() { return workDays; }
    public void setWorkDays(Long workDays) { this.workDays = workDays; }
    public Long getLeaveDays() { return leaveDays; }
    public void setLeaveDays(Long leaveDays) { this.leaveDays = leaveDays; }
    public Long getOvertimeDays() { return overtimeDays; }
    public void setOvertimeDays(Long overtimeDays) { this.overtimeDays = overtimeDays; }
}
