package com.hrms.e2e;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 考试：出题内容 → 作答 → 判分 → 成绩查询。 */
class ExamE2ETest extends BaseE2E {

    private static final String CONTENT = "[" +
            "{\"num\":1,\"title\":\"1+1=?\",\"items\":[\"1\",\"2\",\"3\"],\"ans\":\"2\"}," +
            "{\"num\":2,\"title\":\"2+2=?\",\"items\":[\"3\",\"4\"],\"ans\":\"4\"}" +
            "]";

    @Test
    @DisplayName("作答两题对一题得 50 分，成绩可按工号查到")
    void submitAndScore() {
        String staffId = createStaff("考试员工");
        String examName = unique("考试");

        Map<String, Object> create = new HashMap<>();
        create.put("name", examName);
        create.put("date", "2026-12-01");
        create.put("describe", "e2e");
        create.put("limit", 30);
        create.put("content", CONTENT);
        assertStatus(OK, post("/example/create", create));

        JsonNode list = get("/example/query/" + examName);
        assertStatus(OK, list);
        long exampleId = list.path("msg").get(0).path("id").asLong();

        JsonNode render = get("/example/render_example/" + exampleId);
        assertStatus(OK, render);
        Assertions.assertEquals(2, render.path("msg").path("items").size());

        Map<String, Object> submit = new HashMap<>();
        submit.put("example_id", String.valueOf(exampleId));
        submit.put("staff_id", staffId);
        submit.put("staff_name", "考试员工");
        submit.put("name", examName);
        submit.put("date", "2026-12-01");
        submit.put("content", CONTENT);
        submit.put("commit", "{\"1\":\"2\",\"2\":\"3\"}");
        JsonNode scored = post("/example_score/create", submit);
        assertStatus(OK, scored);
        Assertions.assertEquals(50, scored.path("msg").asLong());

        JsonNode history = get("/example_score/query_by_staff_id/" + staffId);
        assertStatus(OK, history);
        Assertions.assertEquals(50, history.path("msg").get(0).path("score").asLong());
    }
}
