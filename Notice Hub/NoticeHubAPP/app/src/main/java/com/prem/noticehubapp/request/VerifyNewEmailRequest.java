package com.prem.noticehubapp.request;

public class VerifyNewEmailRequest {
    private String newEmail;
    private String otp;

    public VerifyNewEmailRequest(String newEmail, String otp) {
        this.newEmail = newEmail;
        this.otp = otp;
    }

    public String getNewEmail() {
        return newEmail;
    }

    public String getOtp() {
        return otp;
    }
}
