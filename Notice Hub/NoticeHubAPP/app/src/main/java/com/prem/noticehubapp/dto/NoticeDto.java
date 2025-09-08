package com.prem.noticehubapp.dto;

import com.google.gson.annotations.SerializedName;

public class NoticeDto {

    private Long id;
    private String title;
    private String description;
    private String datetime;
    private Long noticeCategoryId;

    // CORRECTED: The SerializedName now correctly matches the backend JSON field "isRead".
    @SerializedName("isRead")
    private boolean isRead;

    @SerializedName("noticeRecipientId")
    private Long noticeRecipientId;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDatetime() { return datetime; }
    public void setDatetime(String datetime) { this.datetime = datetime; }
    public Long getNoticeCategoryId() { return noticeCategoryId; }
    public void setNoticeCategoryId(Long noticeCategoryId) { this.noticeCategoryId = noticeCategoryId; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public Long getNoticeRecipientId() { return noticeRecipientId; }
    public void setNoticeRecipientId(Long noticeRecipientId) { this.noticeRecipientId = noticeRecipientId; }
}
