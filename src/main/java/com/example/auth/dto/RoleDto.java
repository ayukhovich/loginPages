package com.example.auth.dto;

import com.example.auth.entity.Role;

public class RoleDto {
    
    private Long id;
    private String name;
    private String description;
    private boolean defaultRole;
    
    public RoleDto() {}
    
    public RoleDto(Role role) {
        this.id = role.getId();
        this.name = role.getName();
        this.description = role.getDescription();
        this.defaultRole = role.isDefaultRole();
    }
    
    public static RoleDto from(Role role) {
        return new RoleDto(role);
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
