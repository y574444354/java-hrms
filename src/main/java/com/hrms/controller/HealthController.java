package com.hrms.controller;

import com.hrms.common.ApiResult;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 健康检查：对齐 go 版的 GET /ping。 */
@RestController
public class HealthController {

    @GetMapping("/ping")
    public ApiResult<String> ping() {
        return ApiResult.ok("pong");
    }
}
