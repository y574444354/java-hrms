package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.dto.NotificationDTO;
import com.hrms.dto.NotificationEditDTO;
import com.hrms.service.NotificationService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 通知相关，路由与 go 版 main.go 的 /notification 分组一致。 */
@RestController
@RequestMapping("/notification")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/create")
    public ApiResult<Void> create(@Valid @RequestBody NotificationDTO dto) {
        notificationService.create(dto);
        return ApiResult.ok();
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody NotificationEditDTO dto) {
        notificationService.update(dto);
        return ApiResult.ok();
    }

    @DeleteMapping("/delete/{noticeId}")
    public ApiResult<Void> delete(@PathVariable("noticeId") String noticeId) {
        notificationService.delete(noticeId);
        return ApiResult.ok();
    }

    @GetMapping({"/query", "/query/{noticeTitle}"})
    public ApiResult<Object> query(@PathVariable(value = "noticeTitle", required = false) String noticeTitle,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        NotificationService.Page result = notificationService.query(noticeTitle, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }
}
