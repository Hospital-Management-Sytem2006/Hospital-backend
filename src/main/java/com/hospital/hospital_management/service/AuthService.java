package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.*;
import com.hospital.hospital_management.dto.response.JwtAuthResponse;
import com.hospital.hospital_management.dto.response.MessageResponse;

public interface AuthService {

    MessageResponse register(RegisterRequest request);

    JwtAuthResponse login(LoginRequest request);

    JwtAuthResponse refreshToken(RefreshTokenRequest request);

    void logout(Long userId);

    MessageResponse forgotPassword(ForgotPasswordRequest request);

    MessageResponse resetPassword(ResetPasswordRequest request);

    MessageResponse verifyEmail(String token);

    MessageResponse changePassword(Long userId, ChangePasswordRequest request);
}