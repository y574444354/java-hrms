package com.hrms.controller;

import java.util.List;

import com.hrms.common.ApiResult;
import com.hrms.entity.BranchCompany;
import com.hrms.service.CompanyService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 分公司相关，路由与 go 版一致：GET /company/query。 */
@RestController
@RequestMapping("/company")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping("/query")
    public ApiResult<List<BranchCompany>> query() {
        return ApiResult.ok(companyService.list());
    }
}
