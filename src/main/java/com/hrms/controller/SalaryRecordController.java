package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.service.SalaryRecordService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 薪资发放相关，路由与 go 版 main.go 的 /salary_record 分组一致。 */
@RestController
@RequestMapping("/salary_record")
public class SalaryRecordController {

    private final SalaryRecordService salaryRecordService;

    public SalaryRecordController(SalaryRecordService salaryRecordService) {
        this.salaryRecordService = salaryRecordService;
    }

    @GetMapping({"/query", "/query/{staffId}"})
    public ApiResult<Object> query(@PathVariable(value = "staffId", required = false) String staffId,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        SalaryRecordService.Page result = salaryRecordService.query(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/query_history/{staffId}")
    public ApiResult<Object> history(@PathVariable("staffId") String staffId,
                                     @RequestParam(value = "page", required = false) Integer page,
                                     @RequestParam(value = "limit", required = false) Integer limit) {
        SalaryRecordService.Page result = salaryRecordService.history(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/get_salary_record_is_pay_by_id/{id}")
    public ApiResult<Boolean> isPay(@PathVariable("id") Long id) {
        return ApiResult.ok(salaryRecordService.isPaid(id));
    }

    @GetMapping("/pay_salary_record_by_id/{id}")
    public ApiResult<Void> pay(@PathVariable("id") Long id) {
        salaryRecordService.pay(id);
        return ApiResult.ok();
    }
}
