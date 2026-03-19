package com.example.auth.config;

import com.example.auth.service.ActivityLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class SessionTimeoutScheduler {

    @Autowired
    private ActivityLogService activityLogService;


    @Scheduled(fixedRate = 60000)
    public void checkTimeouts() {
        activityLogService.processTimeoutLogouts();
    }
}
