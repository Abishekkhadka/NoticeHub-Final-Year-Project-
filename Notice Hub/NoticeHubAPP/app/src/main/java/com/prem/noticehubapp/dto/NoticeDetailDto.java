package com.prem.noticehubapp.dto;

public class NoticeDetailDto {
    private Long id;
    private String title;
    private String description;
    private String datetime;
    private String noticeCategoryName;
    private String publisherName;
    private String publisherRole;
    private String fileName;
    // NEW: Field for the file's content type
    private String fileContentType;
    private boolean hasFile;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDatetime() { return datetime; }
    public void setDatetime(String datetime) { this.datetime = datetime; }
    public String getNoticeCategoryName() { return noticeCategoryName; }
    public void setNoticeCategoryName(String noticeCategoryName) { this.noticeCategoryName = noticeCategoryName; }
    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }
    public String getPublisherRole() { return publisherRole; }
    public void setPublisherRole(String publisherRole) { this.publisherRole = publisherRole; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFileContentType() { return fileContentType; }
    public void setFileContentType(String fileContentType) { this.fileContentType = fileContentType; }
    public boolean isHasFile() { return hasFile; }
    public void setHasFile(boolean hasFile) { this.hasFile = hasFile; }
}
