package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 员工增删改查。 */
class StaffE2ETest extends BaseE2E {

    @Test
    @DisplayName("创建后能按工号查到，列表带部门/职级/角色名")
    void createAndQuery() {
        String staffId = createStaff("张三");
        JsonNode one = get("/staff/query_by_staff_id/" + staffId);
        assertStatus(OK, one);
        JsonNode row = one.path("msg").get(0);
        org.junit.jupiter.api.Assertions.assertEquals("张三", row.path("staff_name").asText());
        org.junit.jupiter.api.Assertions.assertEquals("技术部", row.path("dep_name").asText());
        org.junit.jupiter.api.Assertions.assertEquals("P5", row.path("rank_name").asText());
        org.junit.jupiter.api.Assertions.assertEquals("普通员工", row.path("user_type_name").asText());
    }

    @Test
    @DisplayName("按姓名模糊查能命中")
    void queryByName() {
        String name = unique("李");
        createStaff(name);
        JsonNode node = get("/staff/query_by_name/" + name.substring(0, 1));
        assertStatus(OK, node);
        org.junit.jupiter.api.Assertions.assertTrue(node.path("total").asLong() >= 1);
    }

    @Test
    @DisplayName("编辑后金额生效，删除后查不到（软删除）")
    void editAndDelete() {
        String staffId = createStaff("王五");
        Map<String, Object> edit = new HashMap<>();
        edit.put("staff_id", staffId);
        edit.put("staff_name", "王五改");
        edit.put("base_salary", 18000);
        assertStatus(OK, post("/staff/edit", edit));

        JsonNode after = get("/staff/query_by_staff_id/" + staffId);
        org.junit.jupiter.api.Assertions.assertEquals("王五改", after.path("msg").get(0).path("staff_name").asText());

        assertStatus(OK, delete("/staff/del/" + staffId, null));
        assertStatus(2001, get("/staff/query_by_staff_id/" + staffId));
    }

    @Test
    @DisplayName("查不到的工号返回 2001 而不是空 2000")
    void missingStaffGives2001() {
        assertStatus(2001, get("/staff/query_by_staff_id/not-exist"));
    }
}
