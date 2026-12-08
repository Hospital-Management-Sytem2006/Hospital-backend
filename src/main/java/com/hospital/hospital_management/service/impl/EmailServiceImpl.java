package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.config.AppProperties;
import com.hospital.hospital_management.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final AppProperties appProperties;

    @Override
    public void sendVerificationEmail(String toEmail, String fullName, String token) {
        String link = appProperties.getFrontendUrl() + "/verify-email?token=" + token;
        send(toEmail, "Verify your email",
                "Hi " + fullName + ",\n\nPlease verify your email by clicking:\n" + link);
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String fullName, String token) {
        String link = appProperties.getFrontendUrl() + "/reset-password?token=" + token;
        send(toEmail, "Reset your password",
                "Hi " + fullName + ",\n\nReset your password by clicking:\n" + link);
    }

    @Override
    public void sendAppointmentReminder(String toEmail, String fullName, String appointmentDetails) {
        send(toEmail, "Appointment Reminder",
                "Hi " + fullName + ",\n\nReminder: " + appointmentDetails);
    }

    @Override
    public void sendPrescriptionReadyEmail(String toEmail, String fullName) {
        send(toEmail, "Prescription Ready",
                "Hi " + fullName + ",\n\nYour prescription is ready for pickup.");
    }

    @Override
    public void sendInvoiceEmail(String toEmail, String fullName, String invoiceDetails) {
        send(toEmail, "Your Invoice",
                "Hi " + fullName + ",\n\n" + invoiceDetails);
    }

    private void send(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            e.printStackTrace(); 
        }
    }
}