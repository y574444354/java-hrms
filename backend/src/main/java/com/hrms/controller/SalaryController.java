package com.hrms.controller;

import com.hrms.auth.AccessGuard;
import com.hrms.common.ApiResult;
import com.hrms.dto.SalaryCreateDTO;
import com.hrms.dto.SalaryEditDTO;
import com.hrms.service.SalaryService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 薪资套账相关，路由与 go 版 main.go 的 /salary 分组一致。 */
@RestController
@RequestMapping("/salary")
public class SalaryController {

    private final SalaryService salaryService;
    private final AccessGuard accessGuard;

    public SalaryController(SalaryService salaryService, AccessGuard accessGuard) {
        this.salaryService = salaryService;
        this.accessGuard = accessGuard;
    }

    @PostMapping("/create")
    public ApiResult<Void> create(@Valid @RequestBody SalaryCreateDTO dto) {
        salaryService.create(dto);
        return ApiResult.ok();
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody SalaryEditDTO dto) {
        salaryService.edit(dto);
        return ApiResult.ok();
    }

    @DeleteMapping("/delete/{salaryId}")
    public ApiResult<Void> delete(@PathVariable("salaryId") String salaryId) {
        salaryService.delete(salaryId);
        return ApiResult.ok();
    }

    @GetMapping({"/query", "/query/{staffId}"})
    public ApiResult<Object> query(@PathVariable(value = "staffId", required = false) String staffId,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        staffId = accessGuard.restrictToList(staffId);
        var result = salaryService.query(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }
}
