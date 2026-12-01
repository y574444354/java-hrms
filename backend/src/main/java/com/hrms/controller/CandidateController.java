package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.dto.CandidateCreateDTO;
import com.hrms.dto.CandidateEditDTO;
import com.hrms.service.CandidateService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 候选人相关，路由与 go 版 main.go 的 /candidate 分组一致。 */
@RestController
@RequestMapping("/candidate")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping("/create")
    public ApiResult<Void> create(@Valid @RequestBody CandidateCreateDTO dto) {
        candidateService.create(dto);
        return ApiResult.ok();
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody CandidateEditDTO dto) {
        candidateService.edit(dto);
        return ApiResult.ok();
    }

    @DeleteMapping("/delete/{candidateId}")
    public ApiResult<Void> delete(@PathVariable("candidateId") String candidateId) {
        candidateService.delete(candidateId);
        return ApiResult.ok();
    }

    @GetMapping("/query_by_name/{name}")
    public ApiResult<Object> queryByName(@PathVariable("name") String name,
                                         @RequestParam(value = "page", required = false) Integer page,
                                         @RequestParam(value = "limit", required = false) Integer limit) {
        CandidateService.Page result = candidateService.queryByName(name, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/query_by_staff_id/{staffId}")
    public ApiResult<Object> queryByStaffId(@PathVariable("staffId") String staffId,
                                            @RequestParam(value = "page", required = false) Integer page,
                                            @RequestParam(value = "limit", required = false) Integer limit) {
        CandidateService.Page result = candidateService.queryByStaffId(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/reject/{id}")
    public ApiResult<Void> reject(@PathVariable("id") Long id) {
        candidateService.reject(id);
        return ApiResult.ok();
    }

    @GetMapping("/accept/{id}")
    public ApiResult<Void> accept(@PathVariable("id") Long id) {
        candidateService.accept(id);
        return ApiResult.ok();
    }
}
