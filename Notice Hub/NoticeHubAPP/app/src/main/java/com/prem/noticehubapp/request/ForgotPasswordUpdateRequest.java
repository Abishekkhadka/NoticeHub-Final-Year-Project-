package com.prem.noticehubapp.request;

public class ForgotPasswordUpdateRequest {
    private String email;
    private String newPassword;

    public ForgotPasswordUpdateRequest(String email, String newPassword) {
        this.email = email;
        this.newPassword = newPassword;
    }

    public String getEmail() {
        return email;
    }

    public String getNewPassword() {
        return newPassword;
    }
}
