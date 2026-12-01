package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 通知与分公司。 */
class NotificationCompanyE2ETest extends BaseE2E {

    @Test
    @DisplayName("分公司列表从默认库读出，非空")
    void companyList() {
        JsonNode node = get("/company/query");
        assertStatus(OK, node);
        Assertions.assertTrue(node.path("msg").size() > 0, "至少有一个分公司");
        Assertions.assertEquals("C001", node.path("msg").get(0).path("branch_id").asText());
    }

    @Test
    @DisplayName("通知：创建、按标题查、编辑、删除")
    void notificationLifecycle() {
        String title = unique("通知");
        Map<String, Object> body = new HashMap<>();
        body.put("notice_title", title);
        body.put("notice_content", "内容");
        body.put("type", "普通通知");
        body.put("date", "2026-12-01");
        assertStatus(OK, post("/notification/create", body));

        JsonNode list = get("/notification/query/all");
        assertStatus(OK, list);
        JsonNode row = null;
        for (JsonNode item : list.path("msg")) {
            if (title.equals(item.path("notice_title").asText())) {
                row = item;
            }
        }
        Assertions.assertNotNull(row, "刚创建的通知应出现在列表里");

        Map<String, Object> edit = new HashMap<>();
        edit.put("id", row.path("id").asLong());
        edit.put("notice_title", title + "-改");
        edit.put("notice_content", "改过");
        edit.put("type", "普通通知");
        edit.put("date", "2026-12-02");
        assertStatus(OK, post("/notification/edit", edit));

        assertStatus(OK, delete("/notification/delete/" + row.path("notice_id").asText(), null));
    }
}
