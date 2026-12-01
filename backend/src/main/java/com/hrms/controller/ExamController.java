package com.hrms.controller;

import java.util.Map;

import com.hrms.common.ApiResult;
import com.hrms.dto.ExampleScoreCreateDTO;
import com.hrms.service.ExamService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 作答与成绩，路径与 go 版一致（go 版 render_example 返回页面，这里返回 JSON）。 */
@RestController
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @GetMapping("/example/render_example/{id}")
    public ApiResult<Map<String, Object>> render(@PathVariable("id") Long id) {
        return ApiResult.ok(examService.render(id));
    }

    @PostMapping("/example_score/create")
    public ApiResult<Long> submit(@Valid @RequestBody ExampleScoreCreateDTO dto) {
        return ApiResult.ok(examService.submit(dto));
    }

    @GetMapping("/example_score/query_by_name/{name}")
    public ApiResult<Object> historyByName(@PathVariable("name") String name,
                                           @RequestParam(value = "page", required = false) Integer page,
                                           @RequestParam(value = "limit", required = false) Integer limit) {
        var result = examService.historyByName(name, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/example_score/query_by_staff_id/{staffId}")
    public ApiResult<Object> historyByStaff(@PathVariable("staffId") String staffId,
                                            @RequestParam(value = "page", required = false) Integer page,
                                            @RequestParam(value = "limit", required = false) Integer limit) {
        var result = examService.historyByStaff(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }
}
