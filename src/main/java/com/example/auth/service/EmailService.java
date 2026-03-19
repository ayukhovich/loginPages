package com.example.auth.service;

import com.example.auth.entity.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    public void sendVerificationEmail(User user) {
        logger.info("Sending verification email to: {}", user.getEmail());
        
        String verificationUrl = baseUrl + "/verify?token=" + user.getVerificationToken();
        
        Context context = new Context();
        context.setVariable("user", user);
        context.setVariable("verificationUrl", verificationUrl);
        
        String htmlContent = templateEngine.process("email/verification", context);
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Verify your account");
            helper.setText(htmlContent, true);
            
            logger.info("Sending email to: {}", user.getEmail());
            mailSender.send(message);
            logger.info("Email sent successfully to: {}", user.getEmail());
        } catch (MessagingException e) {
            logger.error("Failed to send email to: {}", user.getEmail(), e);
            throw new RuntimeException("Failed to send verification email", e);
        } catch (Exception e) {
            logger.error("Unexpected error sending email to: {}", user.getEmail(), e);
            throw new RuntimeException("Failed to send verification email", e);
        }
    }

    public void sendAdminCreatedUserEmail(User user, String plainPassword) {
        logger.info("Sending account creation email to: {}", user.getEmail());
        
        Context context = new Context();
        context.setVariable("user", user);
        context.setVariable("password", plainPassword);
        
        String htmlContent = templateEngine.process("email/admin-created-user", context);
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Your account has been created");
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            logger.info("Account creation email sent successfully to: {}", user.getEmail());
        } catch (MessagingException e) {
            logger.error("Failed to send account creation email to: {}", user.getEmail(), e);
            throw new RuntimeException("Failed to send account creation email", e);
        } catch (Exception e) {
            logger.error("Unexpected error sending account creation email to: {}", user.getEmail(), e);
            throw new RuntimeException("Failed to send account creation email", e);
        }
    }
}
