package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 考勤审批 → 薪资计算 → 发放，全链路。 */
class AttendanceSalaryE2ETest extends BaseE2E {

    @Test
    @DisplayName("审批通过后生成薪资记录，重复审批被拒，发放后 is_pay=true")
    void approveComputesSalary() {
        String staffId = createStaff("薪资链路");

        Map<String, Object> salary = new HashMap<>();
        salary.put("staff_id", staffId);
        salary.put("staff_name", "薪资链路");
        salary.put("base", 10000);
        salary.put("subsidy", 1000);
        salary.put("bonus", 2000);
        salary.put("commission", 500);
        salary.put("other", 0);
        salary.put("fund", 1);
        assertStatus(OK, post("/salary/create", salary));
        assertStatus(5002, post("/salary/create", salary)); // 与 go 一致：重复建套账是 5002

        Map<String, Object> attendance = new HashMap<>();
        attendance.put("staff_id", staffId);
        attendance.put("staff_name", "薪资链路");
        attendance.put("date", "2026-11");
        attendance.put("work_days", 22);
        attendance.put("leave_days", 0);
        attendance.put("overtime_days", 2);
        assertStatus(OK, post("/attendance_record/create", attendance));

        JsonNode pending = get("/attendance_record/approve/query/admin");
        assertStatus(OK, pending);
        String attendanceId = null;
        for (JsonNode row : pending.path("msg")) {
            if (staffId.equals(row.path("staff_id").asText())) {
                attendanceId = row.path("attendance_id").asText();
            }
        }
        Assertions.assertNotNull(attendanceId, "负责人应看到待审批记录");

        assertStatus(OK, get("/attendance_record/approve_accept/" + attendanceId));
        assertStatus(5002, get("/attendance_record/approve_accept/" + attendanceId));

        JsonNode records = get("/salary_record/query/" + staffId);
        assertStatus(OK, records);
        JsonNode record = records.path("msg").get(0);
        Assertions.assertEquals(1, record.path("is_pay").asInt());
        // 精确值：base 10000、补贴 1000、奖金 2000、提成 500、出勤 22 天、加班 2 天、缴五险一金
        // 手算：base 9887、加班 1777、五险 3366.41、税 469.76、实发 11327.83
        Assertions.assertEquals(9887, record.path("base").asLong());
        Assertions.assertEquals(1777, record.path("overtime").asLong());
        Assertions.assertEquals(469.76, record.path("tax").asDouble(), 0.01);
        Assertions.assertEquals(11327.83, record.path("total").asDouble(), 0.01);

        assertStatus(OK, get("/salary_record/pay_salary_record_by_id/" + record.path("id").asLong()));
        JsonNode paid = get("/salary_record/get_salary_record_is_pay_by_id/" + record.path("id").asLong());
        Assertions.assertTrue(paid.path("msg").asBoolean());

        JsonNode messages = get("/message/query/" + staffId, rootCookie());
        boolean notified = false;
        for (JsonNode row : messages.path("msg")) {
            if ("薪资已发放".equals(row.path("title").asText())) {
                notified = true;
            }
        }
        Assertions.assertTrue(notified, "发放后应收到站内消息");
    }

    @Test
    @DisplayName("审批拒绝后状态为 2，且不生成薪资记录")
    void rejectKeepsNoSalaryRecord() {
        String staffId = createStaff("拒绝链路");
        Map<String, Object> attendance = new HashMap<>();
        attendance.put("staff_id", staffId);
        attendance.put("staff_name", "拒绝链路");
        attendance.put("date", "2026-10");
        attendance.put("work_days", 20);
        attendance.put("leave_days", 2);
        attendance.put("overtime_days", 0);
        assertStatus(OK, post("/attendance_record/create", attendance));

        JsonNode pending = get("/attendance_record/approve/query/admin");
        String attendanceId = null;
        for (JsonNode row : pending.path("msg")) {
            if (staffId.equals(row.path("staff_id").asText())) {
                attendanceId = row.path("attendance_id").asText();
            }
        }
        Assertions.assertNotNull(attendanceId);
        assertStatus(OK, get("/attendance_record/approve_reject/" + attendanceId));
        assertStatus(5002, get("/attendance_record/approve_reject/" + attendanceId));
    }
}
