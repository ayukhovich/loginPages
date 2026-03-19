package com.example.auth.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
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

}
