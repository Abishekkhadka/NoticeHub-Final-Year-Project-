package com.prem.noticehubapp.request;

public class ChangeEmailRequest {
    private String currentEmail;
    private String newEmail;

    public ChangeEmailRequest(String currentEmail, String newEmail) {
        this.currentEmail = currentEmail;
        this.newEmail = newEmail;
    }

    public String getCurrentEmail() {
        return currentEmail;
    }

    public String getNewEmail() {
        return newEmail;
    }
}
