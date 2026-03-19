package com.example.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@Entity
@Table(name = "user_deactivations")
public class UserDeactivation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "deactivated_at", nullable = false)
    private LocalDateTime deactivatedAt;

    @Column(name = "reactivates_at")
    private LocalDateTime reactivatesAt;

    @Column
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deactivated_by", nullable = false)
    private User deactivatedByUser;

    @PrePersist
    protected void onCreate() {
        if (deactivatedAt == null) {
            deactivatedAt = LocalDateTime.now();
        }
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
