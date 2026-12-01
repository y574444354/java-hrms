package com.hrms.controller;

import com.hrms.auth.AccessGuard;
import com.hrms.common.ApiResult;
import com.hrms.dto.PasswordEditDTO;
import com.hrms.service.PasswordService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 密码管理，路由与 go 版 main.go 的 /password 分组一致。 */
@RestController
@RequestMapping("/password")
public class PasswordController {

    private final PasswordService passwordService;
    private final AccessGuard accessGuard;

    public PasswordController(PasswordService passwordService, AccessGuard accessGuard) {
        this.passwordService = passwordService;
        this.accessGuard = accessGuard;
    }

    @GetMapping({"/query", "/query/{staffId}"})
    public ApiResult<Object> query(@PathVariable(value = "staffId", required = false) String staffId,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        var result = passwordService.query(staffId, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @PostMapping("/edit")
    public ApiResult<Void> reset(@Valid @RequestBody PasswordEditDTO dto) {
        // supersys 能重置任何人的；其它角色只能改自己的（自助改密）
        if (!accessGuard.isSuper()) {
            accessGuard.requireSelf(dto.getStaffId());
        }
        passwordService.reset(dto);
        return ApiResult.ok();
    }
}
