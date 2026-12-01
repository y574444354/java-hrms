package com.hrms.controller;

import java.util.List;
import java.util.Map;

import com.hrms.auth.AccessGuard;
import com.hrms.common.ApiResult;
import com.hrms.common.ForbiddenException;
import com.hrms.dto.ExampleItem;
import com.hrms.dto.ExampleScoreCreateDTO;
import com.hrms.service.ExampleExcelParser;
import com.hrms.service.ExamService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** 作答与成绩，路径与 go 版一致（go 版 render_example 返回页面，这里返回 JSON）。 */
@RestController
public class ExamController {

    private final ExamService examService;
    private final ExampleExcelParser excelParser;
    private final AccessGuard accessGuard;

    public ExamController(ExamService examService, ExampleExcelParser excelParser, AccessGuard accessGuard) {
        this.examService = examService;
        this.excelParser = excelParser;
        this.accessGuard = accessGuard;
    }

    /** 上传 xlsx 题库，返回解析后的题目 JSON（go 版返回字符串，这里直接给数组）。 */
    @PostMapping("/example/parse_example_content")
    public ApiResult<List<ExampleItem>> parse(@RequestParam("example_excel") MultipartFile file) {
        try {
            return ApiResult.ok(excelParser.parse(file.getInputStream()));
        } catch (java.io.IOException e) {
            throw new com.hrms.common.BizException("读取上传文件失败: " + e.getMessage());
        }
    }

    @GetMapping("/example/render_example/{id}")
    public ApiResult<Map<String, Object>> render(@PathVariable("id") Long id) {
        return ApiResult.ok(examService.render(id));
    }

    @PostMapping("/example_score/create")
    public ApiResult<Long> submit(@Valid @RequestBody ExampleScoreCreateDTO dto) {
        // 只能替自己交卷
        accessGuard.requireSelfIfNormal(dto.getStaffId());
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
        accessGuard.requireSelfIfNormal(staffId);
        var result = examService.historyByStaff(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }
}
