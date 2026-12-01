package com.hrms.e2e;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

/**
 * e2e 基类：启动真实 HTTP 服务 + 内存库，所有断言走真实接口。
 *
 * <p>等价于 go 版 test/e2e，但跑在 JUnit 里，CI 和本地同一条命令。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class BaseE2E {

    @Autowired
    protected TestRestTemplate rest;

    @Autowired
    protected ObjectMapper json;

    private String adminCookie;
    private String rootCookie;

    /** 业务码为 2000 视为成功。 */
    protected static final int OK = 2000;

    protected JsonNode call(HttpMethod method, String path, Object body, String cookie) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add(HttpHeaders.COOKIE, "user_cookie=" + (cookie != null ? cookie : adminCookie()));
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = rest.exchange(path, method, entity, String.class);
        return parse(response);
    }

    protected JsonNode parse(ResponseEntity<String> response) {
        try {
            String body = response.getBody();
            return json.readTree(body == null || body.isBlank() ? "{}" : body);
        } catch (Exception e) {
            throw new AssertionError("响应不是合法 JSON: " + response.getBody(), e);
        }
    }

    protected JsonNode post(String path, Object body) {
        return call(HttpMethod.POST, path, body, null);
    }

    protected JsonNode post(String path, Object body, String cookie) {
        return call(HttpMethod.POST, path, body, cookie);
    }

    protected JsonNode get(String path) {
        return call(HttpMethod.GET, path, null, null);
    }

    protected JsonNode get(String path, String cookie) {
        return call(HttpMethod.GET, path, null, cookie);
    }

    protected JsonNode delete(String path, String cookie) {
        return call(HttpMethod.DELETE, path, null, cookie);
    }

    /** 断言业务码，失败时把整个响应打进断言消息。 */
    protected void assertStatus(int expected, JsonNode body) {
        Assertions.assertEquals(expected, body.path("status").asInt(),
                () -> "响应: " + body);
    }

    /** 默认用 admin 的会话：未登录访问业务接口现在会 401。 */
    protected String adminCookie() {
        if (adminCookie == null) {
            adminCookie = loginAs("admin", "admin1");
        }
        return adminCookie;
    }

    /** 超级管理员 root 的会话：组织架构、角色权限、密码列表只有它能动。 */
    protected String rootCookie() {
        if (rootCookie == null) {
            rootCookie = loginAs("root", "root1");
        }
        return rootCookie;
    }

    /** 登录并返回 user_cookie 的值。 */
    protected String loginAs(String staffId, String password) {
        Map<String, Object> body = new HashMap<>();
        body.put("staff_id", staffId);
        body.put("user_password", password);
        body.put("branch_id", "C001");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> response = rest.exchange(
                "/account/login", HttpMethod.POST, new HttpEntity<>(body, headers), String.class);
        JsonNode node = parse(response);
        assertStatus(OK, node);

        List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        Assertions.assertNotNull(cookies, "登录必须下发 Set-Cookie");
        String raw = cookies.get(0);
        int end = raw.indexOf(';');
        String pair = end >= 0 ? raw.substring(0, end) : raw;
        return pair.substring(pair.indexOf('=') + 1);
    }

    /** 让每个用例的数据互不冲突。 */
    protected String unique(String prefix) {
        return prefix + System.nanoTime();
    }

    /** 身份证列只有 18 位，用「固定前缀 + 12 位纳秒」保证唯一且不超长。 */
    protected String identityNum() {
        String tail = String.valueOf(System.nanoTime());
        return "110101" + tail.substring(Math.max(0, tail.length() - 12));
    }

    /** 造一个员工，返回 staff_id。 */
    protected String createStaff(String name) {
        Map<String, Object> body = new HashMap<>();
        body.put("staff_name", name);
        body.put("leader_staff_id", "admin");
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

        JsonNode node = post("/staff/create", body);
        assertStatus(OK, node);
        return node.path("msg").path("staff_id").asText();
    }
}
