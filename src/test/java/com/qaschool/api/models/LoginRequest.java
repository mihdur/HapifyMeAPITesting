package com.qaschool.api.models;

public class LoginRequest {

    private String log_email;
    private String log_password;

    public String getLog_password() {
        return log_password;
    }

    public String getLog_email() {
        return log_email;
    }

    public LoginRequest(String log_email, String log_password) {
        this.log_email = log_email;
        this.log_password = log_password;
    }
}