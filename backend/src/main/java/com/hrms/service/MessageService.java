package com.hrms.service;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.common.PageQuery;
import com.hrms.common.PageResult;
import com.hrms.entity.Message;
import com.hrms.mapper.MessageMapper;
import com.hrms.mapper.StaffMapper;

import org.springframework.stereotype.Service;

/** 站内消息：替代短信，紧急通知落库后给每个员工发一条。 */
@Service
public class MessageService {

    private final MessageMapper messageMapper;
    private final StaffMapper staffMapper;

    public MessageService(MessageMapper messageMapper, StaffMapper staffMapper) {
        this.messageMapper = messageMapper;
        this.staffMapper = staffMapper;
    }

    /** 给所有在职员工各发一条（目前用于紧急通知）。 */
    public int broadcast(String title, String content, String type) {
        List<String> staffIds = staffMapper.selectStaffIds();
        for (String staffId : staffIds) {
            Message message = new Message();
            message.setStaffId(staffId);
            message.setTitle(title);
            message.setContent(content);
            message.setType(type);
            message.setIsRead(0);
            message.setCreatedAt(LocalDateTime.now());
            messageMapper.insert(message);
        }
        return staffIds.size();
    }

    /** 给单个员工发一条。 */
    public void send(String staffId, String title, String content, String type) {
        Message message = new Message();
        message.setStaffId(staffId);
        message.setTitle(title);
        message.setContent(content);
        message.setType(type);
        message.setIsRead(0);
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);
    }

    public PageResult<Message> query(String staffId, boolean unreadOnly, Integer page, Integer limit) {
        List<Message> rows = messageMapper.page(staffId, unreadOnly, PageQuery.offset(page, limit), PageQuery.limit(page, limit));
        return PageResult.emptyAs2000(rows, messageMapper.total(staffId, unreadOnly));
    }

    public long unreadCount(String staffId) {
        return messageMapper.total(staffId, true);
    }

    /** 这条消息属于谁；不存在返回 null。给行级鉴权用。 */
    public String staffIdOf(Long id) {
        Message message = messageMapper.selectById(id);
        return message == null ? null : message.getStaffId();
    }

    public void markRead(Long id) {
        messageMapper.update(null, new UpdateWrapper<Message>().set("is_read", 1).eq("id", id));
    }

    public void markAllRead(String staffId) {
        messageMapper.update(null, new UpdateWrapper<Message>()
                .set("is_read", 1)
                .eq("staff_id", staffId)
                .eq("is_read", 0));
    }
}
