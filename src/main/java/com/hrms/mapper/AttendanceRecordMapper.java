package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.AttendanceRecord;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 考勤数据访问。 */
public interface AttendanceRecordMapper extends BaseMapper<AttendanceRecord> {

    String COLS = "id, attendance_id, staff_id, staff_name, date, work_days, leave_days, overtime_days, approve";

    @Select("<script>select " + COLS + " from attendance_record where deleted_at is null "
            + "<if test='staffId != null'> and staff_id = #{staffId} </if>"
            + "<if test='staffName != null'> and staff_name = #{staffName} </if>"
            + "<if test='pendingOnly'> and approve = 0 </if>"
            + "<if test='leaderId != null'> and staff_id in (select staff_id from staff where leader_staff_id = #{leaderId} and deleted_at is null) </if>"
            + "order by date desc, id desc"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<AttendanceRecord> page(@Param("staffId") String staffId,
                                @Param("staffName") String staffName,
                                @Param("leaderId") String leaderId,
                                @Param("pendingOnly") boolean pendingOnly,
                                @Param("offset") Integer offset,
                                @Param("limit") Integer limit);

    @Select("<script>select count(*) from attendance_record where deleted_at is null "
            + "<if test='staffId != null'> and staff_id = #{staffId} </if>"
            + "<if test='staffName != null'> and staff_name = #{staffName} </if>"
            + "<if test='pendingOnly'> and approve = 0 </if>"
            + "<if test='leaderId != null'> and staff_id in (select staff_id from staff where leader_staff_id = #{leaderId} and deleted_at is null) </if></script>")
    long total(@Param("staffId") String staffId,
               @Param("staffName") String staffName,
               @Param("leaderId") String leaderId,
               @Param("pendingOnly") boolean pendingOnly);
}
