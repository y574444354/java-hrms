package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** 登录与登出。 */
class AccountE2ETest extends BaseE2E {

    private Map<String, Object> login(String staffId, String password, String branch) {
        Map<String, Object> body = new HashMap<>();
        body.put("staff_id", staffId);
        body.put("user_password", password);
        body.put("branch_id", branch);
        return body;
    }

    @Test
    @DisplayName("正确账号密码登录成功，并下发 user_cookie")
    void loginSucceeds() {
        JsonNode node = post("/account/login", login("admin", "admin1", "C001"));
        assertStatus(OK, node);
    }

    @Test
    @DisplayName("密码错误返回 2001 check fail")
    void loginWithWrongPassword() {
        JsonNode node = post("/account/login", login("admin", "wrong", "C001"));
        assertStatus(2001, node);
    }

    @Test
    @DisplayName("分公司不存在返回 5000")
    void loginWithUnknownBranch() {
        JsonNode node = post("/account/login", login("admin", "admin1", "C999"));
        assertStatus(5000, node);
    }

    @Test
    @DisplayName("请求体不合法返回 5001")
    void loginWithBrokenJson() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> response = rest.exchange("/account/login", HttpMethod.POST,
                new HttpEntity<>("{oops", headers), String.class);
        assertStatus(5001, parse(response));
    }
}
