package com.Lamicons.AuthAmsService.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Email service for sending OTP emails.
 * This is a dummy implementation for demonstration.
 * In production, integrate with services like SendGrid, AWS SES, etc.
 */
@Slf4j
@Service
public class EmailService {
    
    @Value("${app.email.from:noreply@lamicons.com}")
    private String fromEmail;
    
    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;
    
    /**
     * Send OTP email to user
     * 
     * @param toEmail recipient email
     * @param otp the OTP code
     * @param name recipient name (optional)
     */
    public void sendOtpEmail(String toEmail, String otp, String name) {
        log.info("EmailService :: sendOtpEmail() :: Sending OTP email to: {}", toEmail);
        
        if (!emailEnabled) {
            log.info("EmailService :: sendOtpEmail() :: Email disabled. OTP for {}: {}", toEmail, otp);
            return;
        }
        
        try {
            // Dummy implementation - replace with actual email service
            String subject = "Your OTP Code - Lamicons AMS";
            String body = buildOtpEmailBody(otp, name);
            
            // Simulate email sending
            simulateEmailSending(toEmail, subject, body);
            
            log.info("EmailService :: sendOtpEmail() :: OTP email sent successfully to: {}", toEmail);
            
        } catch (Exception e) {
            log.error("EmailService :: sendOtpEmail() :: Failed to send OTP email to: {} - Error: {}", 
                     toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send OTP email", e);
        }
    }
    
    /**
     * Build OTP email body
     */
    private String buildOtpEmailBody(String otp, String name) {
        String greeting = (name != null && !name.trim().isEmpty()) ? "Dear " + name + "," : "Dear User,";
        
        return """
            %s
            
            Your OTP (One-Time Password) for accessing Lamicons Academic Management System is:
            
            %s
            
            This code is valid for 5 minutes only. Please do not share this code with anyone.
            
            If you did not request this code, please ignore this email.
            
            Best regards,
            Lamicons AMS Team
            """.formatted(greeting, otp);
    }
    
    /**
     * Simulate email sending (dummy implementation)
     */
    private void simulateEmailSending(String toEmail, String subject, String body) {
        // In production, replace this with actual email service integration
        log.info("📧 EMAIL SIMULATION 📧");
        log.info("To: {}", toEmail);
        log.info("From: {}", fromEmail);
        log.info("Subject: {}", subject);
        log.info("Body:\n{}", body);
        log.info("📧 END EMAIL SIMULATION 📧");
        
        // Simulate processing delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Send welcome email after successful registration
     */
    public void sendWelcomeEmail(String toEmail, String name) {
        log.info("EmailService :: sendWelcomeEmail() :: Sending welcome email to: {}", toEmail);
        
        if (!emailEnabled) {
            log.info("EmailService :: sendWelcomeEmail() :: Email disabled. Welcome message for: {}", toEmail);
            return;
        }
        
        try {
            String subject = "Welcome to Lamicons AMS";
            String body = buildWelcomeEmailBody(name);
            
            simulateEmailSending(toEmail, subject, body);
            
            log.info("EmailService :: sendWelcomeEmail() :: Welcome email sent successfully to: {}", toEmail);
            
        } catch (Exception e) {
            log.error("EmailService :: sendWelcomeEmail() :: Failed to send welcome email to: {} - Error: {}", 
                     toEmail, e.getMessage(), e);
            // Don't throw exception for welcome emails
        }
    }
    
    /**
     * Build welcome email body
     */
    private String buildWelcomeEmailBody(String name) {
        String greeting = (name != null && !name.trim().isEmpty()) ? "Dear " + name + "," : "Dear User,";
        
        return """
            %s
            
            Welcome to Lamicons Academic Management System!
            
            Your account has been successfully created. You can now access the system using your email address.
            
            Features available to you:
            • Secure OTP-based authentication
            • Access to academic resources
            • Real-time updates and notifications
            
            If you have any questions, please contact our support team.
            
            Best regards,
            Lamicons AMS Team
            """.formatted(greeting);
    }
}