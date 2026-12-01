package com.hrms.controller;

import com.hrms.auth.AccessGuard;
import com.hrms.common.ApiResult;
import com.hrms.common.ForbiddenException;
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
    private final AccessGuard accessGuard;

    public SalaryRecordController(SalaryRecordService salaryRecordService, AccessGuard accessGuard) {
        this.salaryRecordService = salaryRecordService;
        this.accessGuard = accessGuard;
    }

    @GetMapping({"/query", "/query/{staffId}"})
    public ApiResult<Object> query(@PathVariable(value = "staffId", required = false) String staffId,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        staffId = accessGuard.restrictToList(staffId);
        var result = salaryRecordService.query(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/query_history/{staffId}")
    public ApiResult<Object> history(@PathVariable("staffId") String staffId,
                                     @RequestParam(value = "page", required = false) Integer page,
                                     @RequestParam(value = "limit", required = false) Integer limit) {
        accessGuard.requireSelfIfNormal(staffId);
        var result = salaryRecordService.history(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/get_salary_record_is_pay_by_id/{id}")
    public ApiResult<Boolean> isPay(@PathVariable("id") Long id) {
        requireOwner(id);
        return ApiResult.ok(salaryRecordService.isPaid(id));
    }

    @GetMapping("/pay_salary_record_by_id/{id}")
    public ApiResult<Void> pay(@PathVariable("id") Long id) {
        salaryRecordService.pay(id);
        return ApiResult.ok();
    }

    /** normal 只能查自己那条记录；记录不存在按业务异常走。 */
    private void requireOwner(Long id) {
        String owner = salaryRecordService.staffIdOf(id);
        if (owner == null) {
            throw new com.hrms.common.BizException("工资记录不存在");
        }
        accessGuard.requireSelfIfNormal(owner);
    }
}
