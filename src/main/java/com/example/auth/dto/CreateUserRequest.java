package com.example.auth.dto;

import lombok.Getter;

@Getter
public class CreateUserRequest {
    
    private String userId;
    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private String roleName;
    private boolean sendEmail;

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public void setSendEmail(boolean sendEmail) {
        this.sendEmail = sendEmail;
    }
}
