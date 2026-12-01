package com.hrms.controller;

import com.hrms.auth.AccessGuard;
import com.hrms.common.ApiResult;
import com.hrms.dto.StaffCreateDTO;
import com.hrms.dto.StaffEditDTO;
import com.hrms.entity.Staff;
import com.hrms.service.StaffService;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 员工相关，路由与 go 版 main.go 的 /staff 分组逐字一致。
 */
@RestController
@RequestMapping("/staff")
public class StaffController {

    private final StaffService staffService;
    private final AccessGuard accessGuard;

    public StaffController(StaffService staffService, AccessGuard accessGuard) {
        this.staffService = staffService;
        this.accessGuard = accessGuard;
    }

    /** 路径沿用 go 版的 /staff/excel_export（它实际是导入）。 */
    @PostMapping("/excel_export")
    public ApiResult<String> importExcel(@RequestParam("excel_staffs") MultipartFile file) {
        try {
            return ApiResult.ok(staffService.importFromExcel(file.getInputStream()));
        } catch (java.io.IOException e) {
            throw new com.hrms.common.BizException("读取上传文件失败: " + e.getMessage());
        }
    }

    @PostMapping("/create")
    public ApiResult<Staff> create(@Valid @RequestBody StaffCreateDTO dto) {
        return ApiResult.ok(staffService.create(dto));
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody StaffEditDTO dto) {
        // normal 只能改自己的资料
        accessGuard.requireSelfIfNormal(dto.getStaffId());
        staffService.edit(dto);
        return ApiResult.ok();
    }

    @DeleteMapping("/del/{staffId}")
    public ApiResult<Void> delete(@PathVariable("staffId") String staffId) {
        staffService.delete(staffId);
        return ApiResult.ok();
    }

    @GetMapping({"/query", "/query/{staffId}"})
    public ApiResult<Object> query(@PathVariable(value = "staffId", required = false) String staffId,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        var result = staffService.query(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/query_by_name/{staffName}")
    public ApiResult<Object> queryByName(@PathVariable("staffName") String staffName,
                                         @RequestParam(value = "page", required = false) Integer page,
                                         @RequestParam(value = "limit", required = false) Integer limit) {
        var result = staffService.queryByName(staffName, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/query_by_dep/{depName}")
    public ApiResult<Object> queryByDep(@PathVariable("depName") String depName,
                                        @RequestParam(value = "page", required = false) Integer page,
                                        @RequestParam(value = "limit", required = false) Integer limit) {
        var result = staffService.queryByDep(depName, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/query_by_staff_id/{staffId}")
    public ApiResult<Object> queryByStaffId(@PathVariable("staffId") String staffId) {
        var result = staffService.queryByStaffId(staffId);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }
}
