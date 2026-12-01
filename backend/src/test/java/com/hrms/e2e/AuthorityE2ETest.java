package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 权限明细与角色切换。 */
class AuthorityE2ETest extends BaseE2E {

    @Test
    @DisplayName("新增权限明细后，按角色+页面能取到动作串")
    void addAndRead() {
        String model = unique("test_manage");
        Map<String, Object> body = new HashMap<>();
        body.put("user_type", "sys");
        body.put("model", model);
        body.put("name", "测试页");
        body.put("authority_content", "create|query");
        assertStatus(OK, post("/authority/create", body, rootCookie()));

        Map<String, Object> query = new HashMap<>();
        query.put("user_type", "sys");
        query.put("model", model);
        JsonNode node = post("/authority/query_by_user_type_and_model", query, rootCookie());
        assertStatus(OK, node);
        Assertions.assertEquals("create|query", node.path("msg").asText());
    }

    @Test
    @DisplayName("set_normal / set_admin 会改变员工列表里的角色名")
    void switchRole() {
        String staffId = createStaff("角色测试");
        assertStatus(OK, post("/authority/set_normal/" + staffId, null, rootCookie()));
        assertStatus(OK, post("/authority/set_admin/" + staffId, null, rootCookie()));

        JsonNode one = get("/staff/query_by_staff_id/" + staffId);
        Assertions.assertEquals("系统管理员", one.path("msg").get(0).path("user_type_name").asText());
    }
}
