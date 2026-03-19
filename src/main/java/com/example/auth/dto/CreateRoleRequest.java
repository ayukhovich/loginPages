package com.example.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CreateRoleRequest {
    
    private String name;
    private String description;
    private boolean defaultRole;
}
