package com.prem.noticehubapp.request;

public class PasswordUpdateRequest {

    private String email;
    private String newPassword;

    public PasswordUpdateRequest(String email, String newPassword) {
        // Correctly assign the parameters to the class fields
        this.email = email;
        this.newPassword = newPassword;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword( String newPassword) {
        this.newPassword = newPassword;
    }
}
