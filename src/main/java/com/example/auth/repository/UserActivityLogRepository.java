package com.example.auth.repository;

import com.example.auth.entity.UserActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserActivityLogRepository extends JpaRepository<UserActivityLog, Long> {
    
    List<UserActivityLog> findByUserIdOrderByTimestampDesc(String userId);
    
    List<UserActivityLog> findByUserIdAndTimestampBetweenOrderByTimestampDesc(
            String userId, LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT l FROM UserActivityLog l ORDER BY l.timestamp DESC")
    List<UserActivityLog> findRecentLogins();
    
    @Query("SELECT l FROM UserActivityLog l WHERE l.userId = :userId AND l.activityType = 'SESSION_PING' ORDER BY l.timestamp DESC LIMIT 1")
    UserActivityLog findLastPingByUserId(String userId);
    
    void deleteByUserId(String userId);
}
