package com.example.auth.service;

import com.example.auth.dto.ActivityLogDto;
import com.example.auth.entity.User;
import com.example.auth.entity.UserActivityLog;
import com.example.auth.repository.UserActivityLogRepository;
import com.example.auth.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityLogService {

    @Autowired
    private UserActivityLogRepository activityLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.session.timeout-minutes:10}")
    private int sessionTimeoutMinutes;

    @Transactional
    public void logLogin(String userId, HttpServletRequest request) {
        userRepository.findByUserId(userId).ifPresent(user -> {
            UserActivityLog log = new UserActivityLog();
            log.setUser(user);
            log.setActivityType(UserActivityLog.ActivityType.LOGIN);
            log.setIpAddress(getClientIp(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            activityLogRepository.save(log);
            
            updateUserLastActivity(user);
        });
    }

    @Transactional
    public void logLogout(String userId, HttpServletRequest request) {
        userRepository.findByUserId(userId).ifPresent(user -> {
            UserActivityLog log = new UserActivityLog();
            log.setUser(user);
            log.setActivityType(UserActivityLog.ActivityType.LOGOUT);
            log.setIpAddress(getClientIp(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            activityLogRepository.save(log);
        });
    }

    @Transactional
    public void logLoginFailed(String userId, HttpServletRequest request) {
        userRepository.findByUserId(userId).ifPresent(user -> {
            UserActivityLog log = new UserActivityLog();
            log.setUser(user);
            log.setActivityType(UserActivityLog.ActivityType.LOGIN_FAILED);
            log.setIpAddress(getClientIp(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            activityLogRepository.save(log);
        });
    }

    @Transactional
    public void logDeactivationLoginFailure(String userId, String ipAddress) {
        userRepository.findByUserId(userId).ifPresent(user -> {
            UserActivityLog log = new UserActivityLog();
            log.setUser(user);
            log.setActivityType(UserActivityLog.ActivityType.LOGIN_DEACTIVATED);
            log.setIpAddress(ipAddress);
            activityLogRepository.save(log);
        });
    }

    @Transactional
    public void logSessionPing(String userId, HttpServletRequest request) {
        userRepository.findByUserId(userId).ifPresent(user -> {
            UserActivityLog log = new UserActivityLog();
            log.setUser(user);
            log.setActivityType(UserActivityLog.ActivityType.SESSION_PING);
            log.setIpAddress(getClientIp(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            activityLogRepository.save(log);
            
            updateUserLastActivity(user);
        });
    }

    @Transactional
    public void processTimeoutLogouts() {
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusMinutes(sessionTimeoutMinutes);
        
        List<User> users = userRepository.findAll();
        for (User user : users) {
            if (user.isAdmin()) {
                continue;
            }
            if (user.getLastActivity() != null && user.getLastActivity().isBefore(timeoutThreshold)) {
                UserActivityLog log = new UserActivityLog();
                log.setUser(user);
                log.setActivityType(UserActivityLog.ActivityType.LOGOUT_TIMEOUT);
                log.setTimestamp(LocalDateTime.now());
                activityLogRepository.save(log);
                
                user.setLastActivity(null);
                userRepository.save(user);
            }
        }
    }

    private void updateUserLastActivity(User user) {
        user.setLastActivity(LocalDateTime.now());
        userRepository.save(user);
    }

    public List<ActivityLogDto> getUserActivityLogs(String userId) {
        return activityLogRepository.findByUserIdOrderByTimestampDesc(userId)
                .stream()
                .map(log -> new ActivityLogDto(
                        log.getId(),
                        log.getUser().getUserId(),
                        log.getActivityType().name(),
                        log.getTimestamp(),
                        log.getIpAddress()
                ))
                .collect(Collectors.toList());
    }

    public List<ActivityLogDto> getRecentActivityLogs() {
        return activityLogRepository.findRecentLogins()
                .stream()
                .map(log -> new ActivityLogDto(
                        log.getId(),
                        log.getUser().getUserId(),
                        log.getActivityType().name(),
                        log.getTimestamp(),
                        log.getIpAddress()
                ))
                .collect(Collectors.toList());
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
