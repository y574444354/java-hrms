package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.dto.LoginDTO;
import com.hrms.service.AccountService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账号相关，路由与 go 版 main.go 一致：POST /account/login、POST /account/quit。
 */
@RestController
@RequestMapping("/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/login")
    public ApiResult<Void> login(@Valid @RequestBody LoginDTO dto, HttpServletResponse response) {
        accountService.login(dto, response);
        return ApiResult.ok();
    }

    @PostMapping("/quit")
    public ApiResult<Void> quit(HttpServletResponse response) {
        Cookie cookie = new Cookie("user_cookie", "null");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return ApiResult.ok();
    }
}
