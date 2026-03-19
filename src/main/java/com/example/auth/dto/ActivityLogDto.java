package com.example.auth.dto;

import java.time.LocalDateTime;

public class ActivityLogDto {
    
    private Long id;
    private String userId;
    private String activityType;
    private LocalDateTime timestamp;
    private String ipAddress;
    
    public ActivityLogDto() {}
    
    public ActivityLogDto(Long id, String userId, String activityType, LocalDateTime timestamp, String ipAddress) {
        this.id = id;
        this.userId = userId;
        this.activityType = activityType;
        this.timestamp = timestamp;
        this.ipAddress = ipAddress;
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
    
    public String getActivityType() {
        return activityType;
    }
    
    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
}
