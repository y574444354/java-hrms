package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 角色矩阵：接口级（能不能调）+ 行级（只能动自己的）。
 *
 * <p>比 go 版严：go 只用 authority_detail 渲染菜单，接口不校验。
 */
class RoleMatrixE2ETest extends BaseE2E {

    private static final int FORBIDDEN = 403;

    @Test
    @DisplayName("normal：不能删人、不能发通知、不能看密码列表，只能改自己")
    void normalIsReadOnlyOnOthers() {
        String staffId = createStaff("普通员工");
        String other = createStaff("无关同事");
        String cookie = resetAndLogin(staffId, "normal123");

        assertStatus(FORBIDDEN, delete("/staff/del/" + other, cookie));
        assertStatus(FORBIDDEN, post("/staff/create", staffBody("新人"), cookie));
        assertStatus(FORBIDDEN, post("/notification/create", notice(), cookie));
        assertStatus(FORBIDDEN, get("/password/query/all", cookie));
        assertStatus(FORBIDDEN, get("/password/query/" + other, cookie));
        assertStatus(FORBIDDEN, get("/authority/query_by_user_type/normal", cookie));
        assertStatus(FORBIDDEN, get("/message/query/" + other, cookie));

        // 改别人的资料不行，改自己的可以
        Map<String, Object> editOther = staffEdit(other);
        assertStatus(FORBIDDEN, post("/staff/edit", editOther, cookie));
        Map<String, Object> editSelf = staffEdit(staffId);
        assertStatus(OK, post("/staff/edit", editSelf, cookie));

        // 改别人的密码不行，改自己的可以
        assertStatus(FORBIDDEN, post("/password/edit", password(other, "hack1234"), cookie));
        assertStatus(OK, post("/password/edit", password(staffId, "normal123"), cookie));
    }

    @Test
    @DisplayName("normal：考勤 / 工资 / 成绩只能看自己的")
    void normalSeesOnlyOwnRows() {
        String staffId = createStaff("只看自己");
        String other = createStaff("别人");
        String cookie = resetAndLogin(staffId, "normal123");

        assertStatus(FORBIDDEN, post("/attendance_record/create", attendance(other), cookie));
        assertStatus(OK, post("/attendance_record/create", attendance(staffId), cookie));

        JsonNode mine = get("/attendance_record/query/all?page=1&limit=50", cookie);
        assertStatus(OK, mine);
        for (JsonNode row : mine.path("msg")) {
            Assertions.assertEquals(staffId, row.path("staff_id").asText(), "normal 查全部只能拿到自己的");
        }

        assertStatus(FORBIDDEN, get("/attendance_record/query_history/" + other, cookie));
        assertStatus(FORBIDDEN, get("/attendance_record/approve/query/admin", cookie));
        assertStatus(FORBIDDEN, get("/attendance_record/approve_accept/1", cookie));
        assertStatus(FORBIDDEN, get("/salary_record/query_history/" + other, cookie));
        assertStatus(FORBIDDEN, get("/example_score/query_by_name/任意", cookie));
        assertStatus(FORBIDDEN, post("/salary/create", salary(other), cookie));
    }

    @Test
    @DisplayName("sys：业务模块能改，组织架构 / 角色权限 / 密码列表不能碰")
    void sysCannotTouchSuperThings() {
        String staffId = createStaff("sys 的下属");
        assertStatus(FORBIDDEN, post("/depart/create", Map.of("dep_name", unique("部门"), "dep_describe", "x")));
        assertStatus(FORBIDDEN, post("/rank/create", Map.of("rank_name", unique("P"))));
        assertStatus(FORBIDDEN, post("/authority/set_admin/" + staffId, null));
        assertStatus(FORBIDDEN, get("/authority/query_by_user_type/sys"));
        assertStatus(FORBIDDEN, get("/password/query/all"));
        assertStatus(FORBIDDEN, get("/password/query/" + staffId));
        assertStatus(FORBIDDEN, post("/password/edit", password(staffId, "hack1234")));
        assertStatus(FORBIDDEN, get("/message/query/" + staffId));
        assertStatus(OK, post("/password/edit", password("admin", "admin1")));

        assertStatus(OK, post("/staff/create", staffBody("sys 建的人")));
    }

    @Test
    @DisplayName("supersys：全部放行")
    void supersysCanDoEverything() {
        assertStatus(OK, post("/depart/create", Map.of("dep_name", unique("root部门"), "dep_describe", "x"), rootCookie()));
        assertStatus(OK, get("/password/query/all", rootCookie()));
        assertStatus(OK, get("/authority/query_by_user_type/sys", rootCookie()));
    }

    @Test
    @DisplayName("cookie 里伪造 supersys 没用：角色以账号表为准")
    void forgedRoleInCookieIsIgnored() {
        String staffId = createStaff("想当超管");
        resetPassword(staffId, "normal123");
        String legit = loginAs(staffId, "normal123");
        // 把 cookie 的角色段改成 supersys 再发
        String forged = "supersys_" + legit.substring(legit.indexOf('_') + 1);
        assertStatus(FORBIDDEN, delete("/staff/del/" + staffId, forged));
        assertStatus(FORBIDDEN, get("/password/query/all", forged));
        // 账号表里不存在的工号：按未登录处理
        assertStatus(401, get("/staff/query/all", "sys_nobody_C001_566h55CG5ZGY"));
    }

    // ---------- 造数据 ----------

    private String resetAndLogin(String staffId, String password) {
        resetPassword(staffId, password);
        return loginAs(staffId, password);
    }

    private void resetPassword(String staffId, String password) {
        assertStatus(OK, post("/password/edit", password(staffId, password), rootCookie()));
    }

    private Map<String, Object> password(String staffId, String value) {
        Map<String, Object> body = new HashMap<>();
        body.put("staff_id", staffId);
        body.put("password", value);
        return body;
    }

    private Map<String, Object> staffBody(String name) {
        Map<String, Object> body = new HashMap<>();
        body.put("staff_name", name);
        body.put("birthday_str", "1995-05-20");
        body.put("identity_num", identityNum());
        body.put("sex_str", "男");
        body.put("nation", "汉");
        body.put("school", "示例大学");
        body.put("major", "软件工程");
        body.put("edu_level", "本科");
        body.put("base_salary", 15000);
        body.put("card_num", unique("622200"));
        body.put("rank_id", "R001");
        body.put("dep_id", "D001");
        body.put("email", unique("staff") + "@example.com");
        body.put("phone", 13900000000L);
        body.put("entry_date_str", "2024-07-01");
        return body;
    }

    /** 编辑 DTO 必填项：工号 + 姓名。 */
    private Map<String, Object> staffEdit(String staffId) {
        Map<String, Object> body = new HashMap<>();
        body.put("staff_id", staffId);
        body.put("staff_name", "改名" + staffId);
        return body;
    }

    private Map<String, Object> notice() {
        Map<String, Object> body = new HashMap<>();
        body.put("notice_title", unique("通知"));
        body.put("type", "新闻通知");
        body.put("date", "2026-12-01");
        body.put("notice_content", "内容");
        return body;
    }

    private Map<String, Object> attendance(String staffId) {
        Map<String, Object> body = new HashMap<>();
        body.put("staff_id", staffId);
        body.put("staff_name", "随便");
        body.put("date", "2030-03");
        body.put("work_days", 20);
        body.put("leave_days", 0);
        body.put("overtime_days", 0);
        return body;
    }

    private Map<String, Object> salary(String staffId) {
        Map<String, Object> body = new HashMap<>();
        body.put("staff_id", staffId);
        body.put("staff_name", "随便");
        body.put("base", 10000);
        return body;
    }
}
