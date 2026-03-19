package com.example.auth.dto;

import com.example.auth.entity.User;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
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

}
