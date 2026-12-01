package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;

/** 编辑通知入参，与 go 版 model.NotificationEditDTO 一致。 */
public class NotificationEditDTO {

    @NotNull(message = "id 不能为空")
    private Long id;

    @JsonProperty("notice_id")
    private String noticeId;

    @JsonProperty("notice_title")
    private String noticeTitle;

    @JsonProperty("notice_content")
    private String noticeContent;

    private String type;

    private String date;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNoticeId() { return noticeId; }
    public void setNoticeId(String noticeId) { this.noticeId = noticeId; }
    public String getNoticeTitle() { return noticeTitle; }
    public void setNoticeTitle(String noticeTitle) { this.noticeTitle = noticeTitle; }
    public String getNoticeContent() { return noticeContent; }
    public void setNoticeContent(String noticeContent) { this.noticeContent = noticeContent; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
