package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 候选人状态机。 */
class CandidateE2ETest extends BaseE2E {

    private JsonNode findByExactName(String name) {
        return get("/candidate/query_by_name/" + name);
    }

    private void createCandidate(String name) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("job_name", "后端工程师");
        body.put("edu_level", "本科");
        body.put("major", "软件工程");
        body.put("experience", "3 年");
        body.put("describe", "e2e");
        body.put("email", name + "@example.com");
        assertStatus(OK, post("/candidate/create", body));
    }

    @Test
    @DisplayName("录取后状态变 2，再次录取返回 5002")
    void acceptTwiceIsRejected() {
        String name = unique("候选人");
        createCandidate(name);

        JsonNode list = findByExactName(name);
        assertStatus(OK, list);
        long id = list.path("msg").get(0).path("id").asLong();
        Assertions.assertEquals(0, list.path("msg").get(0).path("status").asInt(), "新建应为面试中");

        assertStatus(OK, get("/candidate/accept/" + id));
        JsonNode after = findByExactName(name);
        Assertions.assertEquals(2, after.path("msg").get(0).path("status").asInt());

        assertStatus(5002, get("/candidate/accept/" + id));
        assertStatus(5002, get("/candidate/reject/" + id));
    }
}
