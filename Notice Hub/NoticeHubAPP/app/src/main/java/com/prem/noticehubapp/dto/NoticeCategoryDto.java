package com.prem.noticehubapp.dto;

import com.google.gson.annotations.SerializedName;

public class NoticeCategoryDto {
    @SerializedName("id")
    private Long id;
    @SerializedName("name")
    private String name;
    @SerializedName("deleted")
    private boolean deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    // This is the new method that fixes the dropdown display issue.
    @Override
    public String toString() {
        return name;
    }
}
