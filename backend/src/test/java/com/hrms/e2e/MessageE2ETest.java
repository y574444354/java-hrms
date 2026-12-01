package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 站内消息：紧急通知落库后发给每个员工，并能标记已读。 */
class MessageE2ETest extends BaseE2E {

    @Test
    @DisplayName("紧急通知会给员工发站内信，未读数可清零")
    void urgentNotificationCreatesMessages() {
        String staffId = createStaff("消息测试");
        String title = unique("紧急通知");

        Map<String, Object> notice = new HashMap<>();
        notice.put("notice_title", title);
        notice.put("notice_content", "机房断电演练");
        notice.put("type", "紧急通知");
        notice.put("date", "2026-12-01");
        assertStatus(OK, post("/notification/create", notice));

        JsonNode list = get("/message/query/" + staffId, rootCookie());
        assertStatus(OK, list);
        JsonNode mine = null;
        for (JsonNode row : list.path("msg")) {
            if (title.equals(row.path("title").asText())) {
                mine = row;
            }
        }
        Assertions.assertNotNull(mine, "员工应收到这条站内消息");
        Assertions.assertEquals(0, mine.path("is_read").asInt());

        long unreadBefore = get("/message/unread_count/" + staffId, rootCookie()).path("msg").asLong();
        Assertions.assertTrue(unreadBefore >= 1);
        assertStatus(OK, post("/message/read/" + mine.path("id").asLong(), null, rootCookie()));

        long unreadAfter = get("/message/unread_count/" + staffId, rootCookie()).path("msg").asLong();
        Assertions.assertEquals(unreadBefore - 1, unreadAfter);

        assertStatus(OK, post("/message/read_all/" + staffId, null, rootCookie()));
        Assertions.assertEquals(0, get("/message/unread_count/" + staffId, rootCookie()).path("msg").asLong());
    }
}
