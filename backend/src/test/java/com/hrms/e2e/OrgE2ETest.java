package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 部门与职级。 */
class OrgE2ETest extends BaseE2E {

    private Map<String, Object> dept(String name) {
        Map<String, Object> body = new HashMap<>();
        body.put("dep_describe", "负责" + name);
        body.put("dep_name", name);
        return body;
    }

    @Test
    @DisplayName("部门：创建、重名 2001、删除后消失")
    void departmentLifecycle() {
        String name = unique("测试部门");
        // 组织架构只有 supersys 能改
        JsonNode created = post("/depart/create", dept(name), rootCookie());
        assertStatus(OK, created);
        String depId = created.path("msg").path("dep_id").asText();

        JsonNode dup = post("/depart/create", dept(name), rootCookie());
        assertStatus(2001, dup);
        Assertions.assertEquals("部门名称已存在", dup.path("msg").asText());

        JsonNode one = get("/depart/query/" + depId);
        assertStatus(OK, one);

        assertStatus(OK, delete("/depart/del/" + depId, rootCookie()));
        assertStatus(2001, get("/depart/query/" + depId));
    }

    @Test
    @DisplayName("职级：创建、重名 2001、按名称删除")
    void rankLifecycle() {
        String name = unique("P9");
        Map<String, Object> body = new HashMap<>();
        body.put("rank_name", name);

        JsonNode created = post("/rank/create", body, rootCookie());
        assertStatus(OK, created);
        assertStatus(2001, post("/rank/create", body, rootCookie()));

        assertStatus(OK, delete("/rank/del/" + name, rootCookie()));
        JsonNode all = get("/rank/query/all");
        for (JsonNode row : all.path("msg")) {
            Assertions.assertNotEquals(name, row.path("rank_name").asText());
        }
    }
}
