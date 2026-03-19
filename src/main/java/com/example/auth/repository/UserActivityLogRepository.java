package com.example.auth.repository;

import com.example.auth.entity.UserActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserActivityLogRepository extends JpaRepository<UserActivityLog, Long> {
    
    @Query("SELECT l FROM UserActivityLog l WHERE l.user.userId = :userId ORDER BY l.timestamp DESC")
    List<UserActivityLog> findByUserIdOrderByTimestampDesc(String userId);
    
    @Query("SELECT l FROM UserActivityLog l WHERE l.user.userId = :userId AND l.timestamp BETWEEN :start AND :end ORDER BY l.timestamp DESC")
    List<UserActivityLog> findByUserIdAndTimestampBetweenOrderByTimestampDesc(
            String userId, LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT l FROM UserActivityLog l ORDER BY l.timestamp DESC")
    List<UserActivityLog> findRecentLogins();
    
    @Query("SELECT l FROM UserActivityLog l WHERE l.user.userId = :userId AND l.activityType = 'SESSION_PING' ORDER BY l.timestamp DESC LIMIT 1")
    UserActivityLog findLastPingByUserId(String userId);
    
    @Query("DELETE FROM UserActivityLog l WHERE l.user.userId = :userId")
    void deleteByUserId(String userId);
}
