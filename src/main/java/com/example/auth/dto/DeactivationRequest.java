package com.example.auth.dto;

import java.time.LocalDateTime;

public class DeactivationRequest {
    
    private String userId;
    private LocalDateTime deactivatedAt;
    private LocalDateTime reactivatesAt;
    private String reason;
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public LocalDateTime getDeactivatedAt() {
        return deactivatedAt;
    }
    
    public void setDeactivatedAt(LocalDateTime deactivatedAt) {
        this.deactivatedAt = deactivatedAt;
    }
    
    public LocalDateTime getReactivatesAt() {
        return reactivatesAt;
    }
    
    public void setReactivatesAt(LocalDateTime reactivatesAt) {
        this.reactivatesAt = reactivatesAt;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
}
