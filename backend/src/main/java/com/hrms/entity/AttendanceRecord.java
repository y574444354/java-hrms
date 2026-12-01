package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

/** attendance_record 表，与 go 版 model.AttendanceRecord 对应。 */
@TableName("attendance_record")
public class AttendanceRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String attendanceId;

    private String staffId;

    private String staffName;

    private String date;

    private Long workDays;

    private Long leaveDays;

    private Long overtimeDays;

    private Long approve;

    private LocalDate deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAttendanceId() { return attendanceId; }
    public void setAttendanceId(String attendanceId) { this.attendanceId = attendanceId; }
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
    public Long getApprove() { return approve; }
    public void setApprove(Long approve) { this.approve = approve; }
    public LocalDate getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDate deletedAt) { this.deletedAt = deletedAt; }
}
