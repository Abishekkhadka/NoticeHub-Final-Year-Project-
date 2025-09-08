package com.prem.noticehubapp.response;

import com.google.gson.annotations.SerializedName;

public class JwtResponse {

    private String token;
    private String email;
    private String role;

    @SerializedName("login_status")
    private String login_status;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getLogin_status() {
        return login_status;
    }

    public void setLogin_status(String login_status) {
        this.login_status = login_status;
    }
}
