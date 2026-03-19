package com.example.auth.dto;

import com.example.auth.entity.User;

import java.time.LocalDateTime;

public class UserDto {
    
    private Long id;
    private String userId;
    private String username;
    private String email;
    private RoleDto role;
    private boolean verified;
    private LocalDateTime verificationEmailSentAt;
    private LocalDateTime verifiedAt;
    private boolean manuallyVerified;
    private String verifiedBy;
    
    public UserDto() {}
    
    public UserDto(User user) {
        this.id = user.getId();
        this.userId = user.getUserId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.role = user.getRole() != null ? RoleDto.from(user.getRole()) : null;
        this.verified = user.isVerified();
        this.verificationEmailSentAt = user.getVerificationEmailSentAt();
        this.verifiedAt = user.getVerifiedAt();
        this.manuallyVerified = user.isManuallyVerified();
        this.verifiedBy = user.getVerifiedBy();
    }
    
    public static UserDto from(User user) {
        return new UserDto(user);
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
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public RoleDto getRole() {
        return role;
    }
    
    public void setRole(RoleDto role) {
        this.role = role;
    }
    
    public boolean isVerified() {
        return verified;
    }
    
    public void setVerified(boolean verified) {
        this.verified = verified;
    }
    
    public LocalDateTime getVerificationEmailSentAt() {
        return verificationEmailSentAt;
    }
    
    public void setVerificationEmailSentAt(LocalDateTime verificationEmailSentAt) {
        this.verificationEmailSentAt = verificationEmailSentAt;
    }
    
    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }
    
    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
    
    public boolean isManuallyVerified() {
        return manuallyVerified;
    }
    
    public void setManuallyVerified(boolean manuallyVerified) {
        this.manuallyVerified = manuallyVerified;
    }
    
    public String getVerifiedBy() {
        return verifiedBy;
    }
    
    public void setVerifiedBy(String verifiedBy) {
        this.verifiedBy = verifiedBy;
    }
}
