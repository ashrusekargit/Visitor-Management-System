package com.vms.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.email.from:noreply.vms.enterprise@gmail.com}")
    private String fromEmail;

    @Async
    public void sendEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Email sent successfully to {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    public void sendOtpEmail(String to, String otp) {
        String content = "<div style='font-family: Arial, sans-serif; padding: 20px; background-color: #f4f6f9;'>" +
                "<div style='max-width: 600px; margin: 0 auto; background: white; border-radius: 8px; padding: 30px; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "<h2 style='color: #4F46E5; margin-bottom: 20px;'>Enterprise VMS - Verification Code</h2>" +
                "<p style='font-size: 16px; color: #374151;'>Use the following OTP code to complete your verification/password reset:</p>" +
                "<div style='background-color: #EEF2FF; border: 1px dashed #6366F1; font-size: 28px; font-weight: bold; color: #4338CA; text-align: center; padding: 15px; border-radius: 6px; letter-spacing: 5px; margin: 20px 0;'>" + otp + "</div>" +
                "<p style='font-size: 14px; color: #6B7280;'>This code will expire in 10 minutes. If you did not request this, please ignore this email.</p>" +
                "</div></div>";
        sendEmail(to, "Verification Code - Enterprise VMS", content);
    }

    public void sendVisitorApprovalRequestEmail(String hostEmail, String visitorName, String purpose, String visitDate, String time, String approvalUrl) {
        String content = "<div style='font-family: Arial, sans-serif; padding: 20px; background-color: #f4f6f9;'>" +
                "<div style='max-width: 600px; margin: 0 auto; background: white; border-radius: 8px; padding: 30px; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "<h2 style='color: #4F46E5; margin-bottom: 20px;'>Visitor Entry Approval Request</h2>" +
                "<p style='font-size: 16px; color: #374151;'>Hello, you have a new visitor pending your approval:</p>" +
                "<ul style='font-size: 15px; color: #4B5563; line-height: 1.6;'>" +
                "<li><strong>Visitor Name:</strong> " + visitorName + "</li>" +
                "<li><strong>Purpose:</strong> " + purpose + "</li>" +
                "<li><strong>Scheduled Date:</strong> " + visitDate + " at " + time + "</li>" +
                "</ul>" +
                "<p style='margin-top: 25px;'><a href='" + approvalUrl + "' style='background-color: #4F46E5; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; font-weight: bold; display: inline-block;'>Review & Approve Visit</a></p>" +
                "</div></div>";
        sendEmail(hostEmail, "Action Required: Visitor Entry Request for " + visitorName, content);
    }

    public void sendVisitorPassEmail(String visitorEmail, String visitorName, String passNumber, String qrCodeBase64) {
        String content = "<div style='font-family: Arial, sans-serif; padding: 20px; background-color: #f4f6f9;'>" +
                "<div style='max-width: 600px; margin: 0 auto; background: white; border-radius: 8px; padding: 30px; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "<h2 style='color: #10B981; margin-bottom: 20px;'>Your Visit is Approved!</h2>" +
                "<p style='font-size: 16px; color: #374151;'>Dear " + visitorName + ",</p>" +
                "<p style='font-size: 15px; color: #4B5563;'>Your visitor pass <strong>#" + passNumber + "</strong> is ready. Please present this QR code at the security gate for fast check-in:</p>" +
                "<div style='text-align: center; margin: 20px 0;'><img src='" + qrCodeBase64 + "' alt='Visitor QR Pass' style='width: 180px; height: 180px;' /></div>" +
                "<p style='font-size: 14px; color: #6B7280;'>Keep this email or screenshot handy upon your arrival.</p>" +
                "</div></div>";
        sendEmail(visitorEmail, "Your Approved Visitor Entry Pass - #" + passNumber, content);
    }
}
