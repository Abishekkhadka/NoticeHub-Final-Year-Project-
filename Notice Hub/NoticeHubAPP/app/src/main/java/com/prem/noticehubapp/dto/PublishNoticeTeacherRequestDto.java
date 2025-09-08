package com.prem.noticehubapp.dto;

/**
 * A DTO class for sending a teacher's notice publishing request to the backend.
 * This is a standard class to hold the data before it's converted to JSON.
 */
public class PublishNoticeTeacherRequestDto {
    private String title;
    private String description;
    private Long noticeCategoryId;
    private Long programId;
    private Long semesterId;

    public PublishNoticeTeacherRequestDto(String title, String description, Long noticeCategoryId, Long programId, Long semesterId) {
        this.title = title;
        this.description = description;
        this.noticeCategoryId = noticeCategoryId;
        this.programId = programId;
        this.semesterId = semesterId;
    }

    // Getters and Setters (though not strictly needed for GSON, they are good practice)
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getNoticeCategoryId() {
        return noticeCategoryId;
    }

    public void setNoticeCategoryId(Long noticeCategoryId) {
        this.noticeCategoryId = noticeCategoryId;
    }

    public Long getProgramId() {
        return programId;
    }

    public void setProgramId(Long programId) {
        this.programId = programId;
    }

    public Long getSemesterId() {
        return semesterId;
    }

    public void setSemesterId(Long semesterId) {
        this.semesterId = semesterId;
    }
}

