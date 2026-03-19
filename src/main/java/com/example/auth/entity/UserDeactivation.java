package com.example.auth.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_deactivations")
public class UserDeactivation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private LocalDateTime deactivatedAt;

    private LocalDateTime reactivatesAt;

    private String reason;

    @Column(nullable = false)
    private String deactivatedBy;

    @PrePersist
    protected void onCreate() {
        if (deactivatedAt == null) {
            deactivatedAt = LocalDateTime.now();
        }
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
        return isCurrentlyDeactivatedAt(LocalDateTime.now());
    }

    public boolean isCurrentlyDeactivatedAt(LocalDateTime checkTime) {
        if (reactivatesAt == null) {
            return checkTime.isAfter(deactivatedAt) || checkTime.isEqual(deactivatedAt);
        }
        return (checkTime.isAfter(deactivatedAt) || checkTime.isEqual(deactivatedAt)) && checkTime.isBefore(reactivatesAt);
    }
}
