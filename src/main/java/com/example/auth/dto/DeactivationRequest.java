package com.example.auth.dto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class DeactivationRequest {
    
    private String userId;
    private LocalDateTime deactivatedAt;
    private LocalDateTime reactivatesAt;
    private String reason;

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setDeactivatedAt(LocalDateTime deactivatedAt) {
        this.deactivatedAt = deactivatedAt;
    }

    public void setReactivatesAt(LocalDateTime reactivatesAt) {
        this.reactivatesAt = reactivatesAt;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
