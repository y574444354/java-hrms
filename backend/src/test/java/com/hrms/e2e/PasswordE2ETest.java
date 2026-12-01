package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 密码管理：查询、重置，并用新密码重新登录。 */
class PasswordE2ETest extends BaseE2E {

    @Test
    @DisplayName("重置密码后能用新密码登录")
    void resetPasswordThenLogin() {
        String staffId = createStaff("改密测试");

        JsonNode rows = get("/password/query/" + staffId, rootCookie());
        assertStatus(OK, rows);
        JsonNode row = rows.path("msg").get(0);
        Assertions.assertEquals(staffId, row.path("staff_id").asText());
        Assertions.assertEquals(32, row.path("password").asText().length(), "库里存的是 MD5 摘要");

        Map<String, Object> edit = new HashMap<>();
        edit.put("staff_id", staffId);
        edit.put("password", "newpass123");
        assertStatus(OK, post("/password/edit", edit, rootCookie()));

        Map<String, Object> login = new HashMap<>();
        login.put("staff_id", staffId);
        login.put("user_password", "newpass123");
        login.put("branch_id", "C001");
        assertStatus(OK, post("/account/login", login));
    }

    @Test
    @DisplayName("列表不包含 root / admin")
    void reservedAccountsAreHidden() {
        JsonNode rows = get("/password/query/all", rootCookie());
        assertStatus(OK, rows);
        for (JsonNode row : rows.path("msg")) {
            Assertions.assertNotEquals("admin", row.path("staff_id").asText());
            Assertions.assertNotEquals("root", row.path("staff_id").asText());
        }
    }
}
