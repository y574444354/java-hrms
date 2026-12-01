package com.hrms.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.dto.NotificationDTO;
import com.hrms.dto.NotificationEditDTO;
import com.hrms.entity.Notification;
import com.hrms.mapper.NotificationMapper;

import org.springframework.stereotype.Service;

/** 通知业务，与 go 版 service/notification.go 对应。 */
@Service
public class NotificationService {

    private final NotificationMapper notificationMapper;

    public NotificationService(NotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    /** 列表结果；与 go 版一致，空列表仍返回 2000。 */
    public record Page(int code, long total, List<Notification> rows) {
    }

    public void create(NotificationDTO dto) {
        Notification notification = new Notification();
        notification.setNoticeId(randomId("notice"));
        notification.setNoticeTitle(dto.getNoticeTitle());
        notification.setNoticeContent(dto.getNoticeContent());
        notification.setType(dto.getType());
        notification.setDate(parseDate(dto.getDate()));
        notificationMapper.insert(notification);
        // go 版在这里对「紧急通知」逐个员工发短信；短信通道未移植，见 port-ledger
    }

    public void update(NotificationEditDTO dto) {
        notificationMapper.update(null, new UpdateWrapper<Notification>()
                .set("notice_title", dto.getNoticeTitle())
                .set("notice_content", dto.getNoticeContent())
                .set("type", dto.getType())
                .set("date", parseDate(dto.getDate()))
                .eq("id", dto.getId()));
    }

    public void delete(String noticeId) {
        notificationMapper.update(null, new UpdateWrapper<Notification>()
                .set("deleted_at", LocalDate.now())
                .eq("notice_id", noticeId));
    }

    /** /notification/query 与 /notification/query/{notice_title}；all 表示不过滤。 */
    public Page query(String noticeTitle, Integer page, Integer limit) {
        String filter = ("all".equals(noticeTitle) || noticeTitle == null || noticeTitle.isBlank())
                ? null : noticeTitle;
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<Notification> rows = notificationMapper.page(filter, offset, size);
        return new Page(2000, notificationMapper.total(filter), rows);
    }

    private LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(text.length() > 10 ? text.substring(0, 10) : text);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String randomId(String prefix) {
        return prefix + "_" + ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
    }
}
