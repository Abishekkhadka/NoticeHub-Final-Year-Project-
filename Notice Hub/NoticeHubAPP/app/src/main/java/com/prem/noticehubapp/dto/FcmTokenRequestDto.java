package com.prem.noticehubapp.dto;

import com.google.gson.annotations.SerializedName;

public class FcmTokenRequestDto {
    @SerializedName("token")
    private String token;

    public FcmTokenRequestDto(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}