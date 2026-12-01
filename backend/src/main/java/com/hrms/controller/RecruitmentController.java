package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.dto.RecruitmentCreateDTO;
import com.hrms.dto.RecruitmentEditDTO;
import com.hrms.service.RecruitmentService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 招聘相关，路由与 go 版 main.go 的 /recruitment 分组一致。 */
@RestController
@RequestMapping("/recruitment")
public class RecruitmentController {

    private final RecruitmentService recruitmentService;

    public RecruitmentController(RecruitmentService recruitmentService) {
        this.recruitmentService = recruitmentService;
    }

    @PostMapping("/create")
    public ApiResult<Void> create(@Valid @RequestBody RecruitmentCreateDTO dto) {
        recruitmentService.create(dto);
        return ApiResult.ok();
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody RecruitmentEditDTO dto) {
        recruitmentService.edit(dto);
        return ApiResult.ok();
    }

    @DeleteMapping("/delete/{recruitmentId}")
    public ApiResult<Void> delete(@PathVariable("recruitmentId") String recruitmentId) {
        recruitmentService.delete(recruitmentId);
        return ApiResult.ok();
    }

    @GetMapping({"/query", "/query/{jobName}"})
    public ApiResult<Object> query(@PathVariable(value = "jobName", required = false) String jobName,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        RecruitmentService.Page result = recruitmentService.query(jobName, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }
}
