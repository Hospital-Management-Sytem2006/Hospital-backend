package com.hospital.hospital_management.service;

public interface EmailService {

    void sendVerificationEmail(String toEmail, String fullName, String token);

    void sendPasswordResetEmail(String toEmail, String fullName, String token);

    void sendAppointmentReminder(String toEmail, String fullName, String appointmentDetails);

    void sendPrescriptionReadyEmail(String toEmail, String fullName);

    void sendInvoiceEmail(String toEmail, String fullName, String invoiceDetails);
}