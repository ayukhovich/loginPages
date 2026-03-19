package com.example.auth.config;

import com.example.auth.service.ActivityLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class SessionTimeoutScheduler {

    private final ActivityLogService activityLogService;

    @Autowired
    public SessionTimeoutScheduler(ActivityLogService activityLogService) {
        this.activityLogService = activityLogService;
    }

    @Scheduled(fixedRate = 60000)
    public void checkTimeouts() {
        activityLogService.processTimeoutLogouts();
    }
}
