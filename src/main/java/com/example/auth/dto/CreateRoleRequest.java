package com.example.auth.dto;

public class CreateRoleRequest {
    
    private String name;
    private String description;
    private boolean defaultRole;
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public boolean isDefaultRole() {
        return defaultRole;
    }
    
    public void setDefaultRole(boolean defaultRole) {
        this.defaultRole = defaultRole;
    }
}
