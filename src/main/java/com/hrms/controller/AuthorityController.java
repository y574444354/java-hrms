package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.dto.AddAuthorityDetailDTO;
import com.hrms.dto.GetAuthorityDetailDTO;
import com.hrms.dto.UpdateAuthorityDetailDTO;
import com.hrms.service.AuthorityService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 权限相关，路由与 go 版 main.go 的 /authority 分组一致。 */
@RestController
@RequestMapping("/authority")
public class AuthorityController {

    private final AuthorityService authorityService;

    public AuthorityController(AuthorityService authorityService) {
        this.authorityService = authorityService;
    }

    @PostMapping("/create")
    public ApiResult<Void> create(@Valid @RequestBody AddAuthorityDetailDTO dto) {
        authorityService.add(dto);
        return ApiResult.ok();
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody UpdateAuthorityDetailDTO dto) {
        authorityService.update(dto);
        return ApiResult.ok();
    }

    @GetMapping("/query_by_user_type/{userType}")
    public ApiResult<Object> queryByUserType(@PathVariable("userType") String userType,
                                             @RequestParam(value = "page", required = false) Integer page,
                                             @RequestParam(value = "limit", required = false) Integer limit) {
        AuthorityService.Page result = authorityService.listByUserType(userType, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @PostMapping("/query_by_user_type_and_model")
    public ApiResult<String> queryByUserTypeAndModel(@Valid @RequestBody GetAuthorityDetailDTO dto) {
        return ApiResult.ok(authorityService.contentOf(dto));
    }

    @PostMapping("/set_admin/{staffId}")
    public ApiResult<Void> setAdmin(@PathVariable("staffId") String staffId) {
        authorityService.setAdmin(staffId);
        return ApiResult.ok();
    }

    @PostMapping("/set_normal/{staffId}")
    public ApiResult<Void> setNormal(@PathVariable("staffId") String staffId) {
        authorityService.setNormal(staffId);
        return ApiResult.ok();
    }
}
