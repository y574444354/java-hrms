package com.hrms.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.hrms.common.PageResult;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.dto.NotificationDTO;
import com.hrms.dto.NotificationEditDTO;
import com.hrms.entity.Notification;
import com.hrms.common.SmsSender;
import com.hrms.mapper.NotificationMapper;
import com.hrms.mapper.StaffMapper;

import org.springframework.stereotype.Service;

/** 通知业务，与 go 版 service/notification.go 对应。 */
@Service
public class NotificationService {

    private final NotificationMapper notificationMapper;
    private final StaffMapper staffMapper;
    private final SmsSender smsSender;

    public NotificationService(NotificationMapper notificationMapper, StaffMapper staffMapper, SmsSender smsSender) {
        this.notificationMapper = notificationMapper;
        this.staffMapper = staffMapper;
        this.smsSender = smsSender;
    }

    public void create(NotificationDTO dto) {
        Notification notification = new Notification();
        notification.setNoticeId(randomId("notice"));
        notification.setNoticeTitle(dto.getNoticeTitle());
        notification.setNoticeContent(dto.getNoticeContent());
        notification.setType(dto.getType());
        notification.setDate(parseDate(dto.getDate()));
        notificationMapper.insert(notification);
        if ("紧急通知".equals(notification.getType())) {
            for (Long phone : staffMapper.selectPhones()) {
                smsSender.send("notice", String.valueOf(phone), notification.getNoticeTitle());
            }
        }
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
    public PageResult<Notification> query(String noticeTitle, Integer page, Integer limit) {
        String filter = ("all".equals(noticeTitle) || noticeTitle == null || noticeTitle.isBlank())
                ? null : noticeTitle;
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<Notification> rows = notificationMapper.page(filter, offset, size);
        return PageResult.emptyAs2000(rows, notificationMapper.total(filter));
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
