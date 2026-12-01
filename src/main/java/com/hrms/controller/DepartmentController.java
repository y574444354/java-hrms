package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.dto.DepartmentCreateDTO;
import com.hrms.dto.DepartmentEditDTO;
import com.hrms.entity.Department;
import com.hrms.service.DepartmentService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 部门相关，路由与 go 版 main.go 的 /depart 分组一致。 */
@RestController
@RequestMapping("/depart")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @PostMapping("/create")
    public ApiResult<Department> create(@Valid @RequestBody DepartmentCreateDTO dto) {
        return ApiResult.ok(departmentService.create(dto));
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody DepartmentEditDTO dto) {
        departmentService.edit(dto);
        return ApiResult.ok();
    }

    @DeleteMapping("/del/{depId}")
    public ApiResult<Void> delete(@PathVariable("depId") String depId) {
        departmentService.delete(depId);
        return ApiResult.ok();
    }

    @GetMapping({"/query", "/query/{depId}"})
    public ApiResult<Object> query(@PathVariable(value = "depId", required = false) String depId,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        DepartmentService.Page result = departmentService.query(depId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }
}
