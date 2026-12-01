package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.dto.ExampleCreateDTO;
import com.hrms.dto.ExampleEditDTO;
import com.hrms.service.ExampleService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 考试相关，路由与 go 版 main.go 的 /example 分组一致（出题解析与作答页未移植）。 */
@RestController
@RequestMapping("/example")
public class ExampleController {

    private final ExampleService exampleService;

    public ExampleController(ExampleService exampleService) {
        this.exampleService = exampleService;
    }

    @PostMapping("/create")
    public ApiResult<Void> create(@Valid @RequestBody ExampleCreateDTO dto) {
        exampleService.create(dto);
        return ApiResult.ok();
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody ExampleEditDTO dto) {
        exampleService.edit(dto);
        return ApiResult.ok();
    }

    @DeleteMapping("/delete/{exampleId}")
    public ApiResult<Void> delete(@PathVariable("exampleId") String exampleId) {
        exampleService.delete(exampleId);
        return ApiResult.ok();
    }

    @GetMapping({"/query", "/query/{name}"})
    public ApiResult<Object> query(@PathVariable(value = "name", required = false) String name,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        ExampleService.Page result = exampleService.query(name, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }
}
