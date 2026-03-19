package com.example.auth.dto;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class UserDeactivationDto {
    
    private Long id;
    private String userId;
    private LocalDateTime deactivatedAt;
    private LocalDateTime reactivatesAt;
    private String reason;
    private String deactivatedBy;
    private boolean currentlyDeactivated;
    private boolean indefinite;
    
    public UserDeactivationDto() {}
    
    public UserDeactivationDto(Long id, String userId, LocalDateTime deactivatedAt, 
                              LocalDateTime reactivatesAt, String reason, 
                              String deactivatedBy, boolean currentlyDeactivated) {
        this.id = id;
        this.userId = userId;
        this.deactivatedAt = deactivatedAt;
        this.reactivatesAt = reactivatesAt;
        this.reason = reason;
        this.deactivatedBy = deactivatedBy;
        this.currentlyDeactivated = currentlyDeactivated;
        this.indefinite = reactivatesAt == null;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public String getDeactivatedBy() {
        return deactivatedBy;
    }
    
    public void setDeactivatedBy(String deactivatedBy) {
        this.deactivatedBy = deactivatedBy;
    }
    
    public boolean isCurrentlyDeactivated() {
        return currentlyDeactivated;
    }
    
    public void setCurrentlyDeactivated(boolean currentlyDeactivated) {
        this.currentlyDeactivated = currentlyDeactivated;
    }
    
    public boolean isIndefinite() {
        return indefinite;
    }
    
    public void setIndefinite(boolean indefinite) {
        this.indefinite = indefinite;
    }
    
    public String getTimeRemaining() {
        if (reactivatesAt == null) {
            return "Indefinite";
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(reactivatesAt)) {
            return "Expired";
        }
        long hours = ChronoUnit.HOURS.between(now, reactivatesAt);
        long minutes = ChronoUnit.MINUTES.between(now, reactivatesAt) % 60;
        if (hours > 24) {
            long days = hours / 24;
            hours = hours % 24;
            return String.format("%d days, %d hours", days, hours);
        }
        if (hours > 0) {
            return String.format("%d hours, %d minutes", hours, minutes);
        }
        return String.format("%d minutes", minutes);
    }
}
