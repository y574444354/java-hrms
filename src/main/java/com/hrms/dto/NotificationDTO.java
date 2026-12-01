package com.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

/** 新增通知入参，与 go 版 model.NotificationDTO 一致。 */
public class NotificationDTO {

    @NotBlank(message = "notice_title 不能为空")
    @JsonProperty("notice_title")
    private String noticeTitle;

    @NotBlank(message = "notice_content 不能为空")
    @JsonProperty("notice_content")
    private String noticeContent;

    @NotBlank(message = "type 不能为空")
    private String type;

    @NotBlank(message = "date 不能为空")
    private String date;

    public String getNoticeTitle() { return noticeTitle; }
    public void setNoticeTitle(String noticeTitle) { this.noticeTitle = noticeTitle; }
    public String getNoticeContent() { return noticeContent; }
    public void setNoticeContent(String noticeContent) { this.noticeContent = noticeContent; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
