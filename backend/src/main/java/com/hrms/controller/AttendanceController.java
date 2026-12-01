package com.hrms.controller;

import com.hrms.auth.AccessGuard;
import com.hrms.common.ApiResult;
import com.hrms.common.ForbiddenException;
import com.hrms.dto.AttendanceCreateDTO;
import com.hrms.dto.AttendanceEditDTO;
import com.hrms.service.AttendanceService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 考勤相关，路由与 go 版 main.go 的 /attendance_record 分组一致。 */
@RestController
@RequestMapping("/attendance_record")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final AccessGuard accessGuard;

    public AttendanceController(AttendanceService attendanceService, AccessGuard accessGuard) {
        this.attendanceService = attendanceService;
        this.accessGuard = accessGuard;
    }

    @PostMapping("/create")
    public ApiResult<Void> create(@Valid @RequestBody AttendanceCreateDTO dto) {
        accessGuard.requireSelfIfNormal(dto.getStaffId());
        attendanceService.create(dto);
        return ApiResult.ok();
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody AttendanceEditDTO dto) {
        accessGuard.requireSelfIfNormal(dto.getStaffId());
        attendanceService.edit(dto);
        return ApiResult.ok();
    }

    @DeleteMapping("/delete/{attendanceId}")
    public ApiResult<Void> delete(@PathVariable("attendanceId") String attendanceId) {
        attendanceService.delete(attendanceId);
        return ApiResult.ok();
    }

    @GetMapping({"/query", "/query/{staffId}"})
    public ApiResult<Object> query(@PathVariable(value = "staffId", required = false) String staffId,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        // normal 查「全部」时收窄成自己的
        staffId = accessGuard.restrictToList(staffId);
        var result = attendanceService.query(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    /** query_history/all 也会落到这里，null 分支等价于全部。 */
    @GetMapping("/query_history/{staffId}")
    public ApiResult<Object> history(@PathVariable("staffId") String staffId,
                                     @RequestParam(value = "page", required = false) Integer page,
                                     @RequestParam(value = "limit", required = false) Integer limit) {
        accessGuard.requireSelfIfNormal(staffId);
        var result = attendanceService.history(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/query_history_by_name/{staffName}")
    public ApiResult<Object> historyByName(@PathVariable("staffName") String staffName,
                                           @RequestParam(value = "page", required = false) Integer page,
                                           @RequestParam(value = "limit", required = false) Integer limit) {
        // 按姓名查等于能看任何人的，normal 不给
        if (accessGuard.isNormal()) {
            throw new ForbiddenException("只能查自己的考勤");
        }
        var result = attendanceService.historyByName(staffName, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/get_attend_record_is_pay/{staffId}/{date}")
    public ApiResult<Boolean> isPay(@PathVariable("staffId") String staffId, @PathVariable("date") String date) {
        accessGuard.requireSelfIfNormal(staffId);
        return ApiResult.ok(attendanceService.isPaid(staffId, date));
    }

    @GetMapping("/approve/query/{leaderStaffId}")
    public ApiResult<Object> pendingForLeader(@PathVariable("leaderStaffId") String leaderStaffId) {
        // 待审批列表是「我是他上级」的那些，normal 只能看自己名下的
        accessGuard.requireSelfIfNormal(leaderStaffId);
        var result = attendanceService.pendingForLeader(leaderStaffId);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/approve_accept/{attendId}")
    public ApiResult<Void> approveAccept(@PathVariable("attendId") String attendId) {
        attendanceService.approve(attendId);
        return ApiResult.ok();
    }

    @GetMapping("/approve_reject/{attendId}")
    public ApiResult<Void> approveReject(@PathVariable("attendId") String attendId) {
        attendanceService.reject(attendId);
        return ApiResult.ok();
    }
}
