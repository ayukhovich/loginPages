package com.example.auth.dto;

public class ApiKeyResponse {
    
    private String apiKey;
    private String userId;
    private String expiresAt;
    private long lifetimeHours;
    
    public ApiKeyResponse() {}
    
    public ApiKeyResponse(String apiKey, String userId, String expiresAt, long lifetimeHours) {
        this.apiKey = apiKey;
        this.userId = userId;
        this.expiresAt = expiresAt;
        this.lifetimeHours = lifetimeHours;
    }
    
    public String getApiKey() {
        return apiKey;
    }
    
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public long getLifetimeHours() {
        return lifetimeHours;
    }
    
    public void setLifetimeHours(long lifetimeHours) {
        this.lifetimeHours = lifetimeHours;
    }
}
