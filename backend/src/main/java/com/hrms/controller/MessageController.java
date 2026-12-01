package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.service.MessageService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 站内消息。 */
@RestController
@RequestMapping("/message")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/query/{staffId}")
    public ApiResult<Object> query(@PathVariable("staffId") String staffId,
                                   @RequestParam(value = "unreadOnly", required = false, defaultValue = "false") boolean unreadOnly,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        var result = messageService.query(staffId, unreadOnly, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }

    @GetMapping("/unread_count/{staffId}")
    public ApiResult<Long> unreadCount(@PathVariable("staffId") String staffId) {
        return ApiResult.ok(messageService.unreadCount(staffId));
    }

    @PostMapping("/read/{id}")
    public ApiResult<Void> read(@PathVariable("id") Long id) {
        messageService.markRead(id);
        return ApiResult.ok();
    }

    @PostMapping("/read_all/{staffId}")
    public ApiResult<Void> readAll(@PathVariable("staffId") String staffId) {
        messageService.markAllRead(staffId);
        return ApiResult.ok();
    }
}
