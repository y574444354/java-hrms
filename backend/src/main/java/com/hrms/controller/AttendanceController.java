package com.hrms.controller;

import com.hrms.common.ApiResult;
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

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/create")
    public ApiResult<Void> create(@Valid @RequestBody AttendanceCreateDTO dto) {
        attendanceService.create(dto);
        return ApiResult.ok();
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody AttendanceEditDTO dto) {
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
        AttendanceService.Page result = attendanceService.query(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    /** query_history/all 也会落到这里，null 分支等价于全部。 */
    @GetMapping("/query_history/{staffId}")
    public ApiResult<Object> history(@PathVariable("staffId") String staffId,
                                     @RequestParam(value = "page", required = false) Integer page,
                                     @RequestParam(value = "limit", required = false) Integer limit) {
        AttendanceService.Page result = attendanceService.history(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/query_history_by_name/{staffName}")
    public ApiResult<Object> historyByName(@PathVariable("staffName") String staffName,
                                           @RequestParam(value = "page", required = false) Integer page,
                                           @RequestParam(value = "limit", required = false) Integer limit) {
        AttendanceService.Page result = attendanceService.historyByName(staffName, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/get_attend_record_is_pay/{staffId}/{date}")
    public ApiResult<Boolean> isPay(@PathVariable("staffId") String staffId, @PathVariable("date") String date) {
        return ApiResult.ok(attendanceService.isPaid(staffId, date));
    }

    @GetMapping("/approve/query/{leaderStaffId}")
    public ApiResult<Object> pendingForLeader(@PathVariable("leaderStaffId") String leaderStaffId) {
        AttendanceService.Page result = attendanceService.pendingForLeader(leaderStaffId);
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
