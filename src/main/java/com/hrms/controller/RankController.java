package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.dto.RankCreateDTO;
import com.hrms.dto.RankEditDTO;
import com.hrms.entity.Rank;
import com.hrms.service.RankService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 职级相关，路由与 go 版 main.go 的 /rank 分组一致。 */
@RestController
@RequestMapping("/rank")
public class RankController {

    private final RankService rankService;

    public RankController(RankService rankService) {
        this.rankService = rankService;
    }

    @PostMapping("/create")
    public ApiResult<Rank> create(@Valid @RequestBody RankCreateDTO dto) {
        return ApiResult.ok(rankService.create(dto));
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody RankEditDTO dto) {
        rankService.edit(dto);
        return ApiResult.ok();
    }

    @DeleteMapping("/del/{rankId}")
    public ApiResult<Void> delete(@PathVariable("rankId") String rankId) {
        rankService.delete(rankId);
        return ApiResult.ok();
    }

    @GetMapping({"/query", "/query/{rankId}"})
    public ApiResult<Object> query(@PathVariable(value = "rankId", required = false) String rankId,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        RankService.Page result = rankService.query(rankId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }
}
