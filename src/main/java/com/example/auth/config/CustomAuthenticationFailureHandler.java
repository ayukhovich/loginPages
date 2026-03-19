package com.example.auth.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomAuthenticationFailureHandler.class);

    private final ApplicationContext applicationContext;

    @Autowired
    public CustomAuthenticationFailureHandler(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        
        String redirectUrl = "/login?error=true";
        String errorMessage = exception.getMessage();
        String ipAddress = getClientIp(request);
        
        if (errorMessage != null && errorMessage.startsWith("USER_DEACTIVATED:")) {
            String userId = errorMessage.substring("USER_DEACTIVATED:".length());
            
            logger.warn("Login failed - deactivated user: {} from IP: {}", userId, ipAddress);
            
            try {
                applicationContext.getBean(com.example.auth.service.ActivityLogService.class)
                    .logDeactivationLoginFailure(userId, ipAddress);
            } catch (Exception e) {
                logger.error("Failed to log deactivation login failure", e);
            }
            
            try {
                String deactivationMessage = applicationContext.getBean(com.example.auth.service.DeactivationService.class)
                    .getDeactivationMessage(userId);
                String fullMessage = "Your account has been deactivated. " + deactivationMessage;
                String encodedMessage = URLEncoder.encode(fullMessage, StandardCharsets.UTF_8);
                redirectUrl = "/login?deactivated=true&reason=" + encodedMessage;
            } catch (Exception e) {
                logger.error("Failed to get deactivation message", e);
                redirectUrl = "/login?deactivated=true";
            }
        } else if (errorMessage != null && errorMessage.contains("verify")) {
            redirectUrl = "/login?unverified=true";
        }
        
        response.sendRedirect(redirectUrl);
    }
    
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
