package com.example.auth.repository;

import com.example.auth.entity.UserDeactivation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserDeactivationRepository extends JpaRepository<UserDeactivation, Long> {
    
    @Query("SELECT d FROM UserDeactivation d WHERE d.user.userId = :userId ORDER BY d.deactivatedAt DESC")
    List<UserDeactivation> findByUserIdOrderByDeactivatedAtDesc(String userId);
    
    @Query("SELECT d FROM UserDeactivation d WHERE d.user.userId = :userId ORDER BY d.deactivatedAt DESC LIMIT 1")
    Optional<UserDeactivation> findLatestByUserId(String userId);
    
    @Query("DELETE FROM UserDeactivation d WHERE d.user.userId = :userId")
    void deleteByUserId(String userId);
}
