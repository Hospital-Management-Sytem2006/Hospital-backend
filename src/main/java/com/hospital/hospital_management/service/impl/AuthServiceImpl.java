package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.config.AppProperties;
import com.hospital.hospital_management.dto.request.*;
import com.hospital.hospital_management.dto.response.JwtAuthResponse;
import com.hospital.hospital_management.dto.response.MessageResponse;
import com.hospital.hospital_management.dto.response.UserResponse;
import com.hospital.hospital_management.entity.*;
import com.hospital.hospital_management.enums.RoleName;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.DuplicateResourceException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.exception.TokenExpiredException;
import com.hospital.hospital_management.mapper.UserMapper;
import com.hospital.hospital_management.repository.*;
import com.hospital.hospital_management.security.CustomUserDetails;
import com.hospital.hospital_management.security.jwt.JwtService;
import com.hospital.hospital_management.service.AuthService;
import com.hospital.hospital_management.service.EmailService;
import com.hospital.hospital_management.service.LoginAttemptService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.hospital.hospital_management.annotation.Auditable;
import com.hospital.hospital_management.enums.AuditAction;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailVerificationRepository emailVerificationRepository;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final EmailService emailService;
    private final AppProperties appProperties;
    private final LoginAttemptService loginAttemptService;
        private final jakarta.servlet.http.HttpServletRequest httpServletRequest;

        @Override
        @Transactional
        public MessageResponse register(RegisterRequest request) {

                if (userRepository.existsByUsername(request.getUsername())) {
                throw new DuplicateResourceException("Username already exists: " + request.getUsername());
                }
                if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("Email already registered: " + request.getEmail());
                }

                Role patientRole = roleRepository.findByName(RoleName.PATIENT)
                        .orElseThrow(() -> new ResourceNotFoundException("Role", "name", RoleName.PATIENT));

                Set<Role> roles = new HashSet<>();
                roles.add(patientRole);

                User user = User.builder()
                        .username(request.getUsername())
                        .email(request.getEmail())
                        .password(passwordEncoder.encode(request.getPassword()))
                        .fullName(request.getFullName())
                        .phone(request.getPhone())
                        .enabled(true)
                        .emailVerified(false)
                        .roles(roles)
                        .build();

                User savedUser = userRepository.save(user);

                // Create email verification token
                String verificationToken = UUID.randomUUID().toString();
                EmailVerification verification = EmailVerification.builder()
                        .user(savedUser)
                        .token(verificationToken)
                        .expiryDate(Instant.now().plusSeconds(86400)) // 24h
                        .verified(false)
                        .build();
                emailVerificationRepository.save(verification);

                emailService.sendVerificationEmail(savedUser.getEmail(), savedUser.getFullName(), verificationToken);

                return MessageResponse.builder()
                        .message("Registration successful. Please check your email to verify your account.")
                        .build();
        }

                // Update the login() method's return statement:

       // Add these fields to the constructor-injected dependencies
        

        @Override
        public JwtAuthResponse login(LoginRequest request) {

        String identifier = request.getUsernameOrEmail();
        String ipAddress = getClientIp();

        loginAttemptService.checkNotLocked(identifier);

        try {
                Authentication authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(identifier, request.getPassword())
                );

                loginAttemptService.recordSuccess(identifier);

                CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
                User user = userDetails.getUser();

                String accessToken = jwtService.generateAccessToken(userDetails);
                String refreshTokenValue = jwtService.generateRefreshTokenValue(userDetails);

                refreshTokenRepository.findByUser(user).ifPresent(refreshTokenRepository::delete);

                RefreshToken refreshToken = RefreshToken.builder()
                        .user(user)
                        .token(refreshTokenValue)
                        .expiryDate(Instant.now().plusMillis(appProperties.getJwt().getRefreshTokenExpirationMs()))
                        .build();
                refreshTokenRepository.save(refreshToken);

                UserResponse userResponse = userMapper.toResponse(user);

                return JwtAuthResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshTokenValue)
                        .tokenType("Bearer")
                        .user(userResponse)
                        .mustChangePassword(user.isMustChangePassword())
                        .build();

        } catch (org.springframework.security.authentication.BadCredentialsException ex) {
                loginAttemptService.recordFailure(identifier, ipAddress);
                throw ex;
        }
        }

        private String getClientIp() {
        String xForwardedFor = httpServletRequest.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
                return xForwardedFor.split(",")[0].trim();
        }
        return httpServletRequest.getRemoteAddr();
        }
    @Override
    @Transactional
    public JwtAuthResponse refreshToken(RefreshTokenRequest request) {

        RefreshToken storedToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        if (storedToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(storedToken);
            throw new TokenExpiredException("Refresh token expired. Please log in again.");
        }

        User user = storedToken.getUser();
        CustomUserDetails userDetails = new CustomUserDetails(user);

        String newAccessToken = jwtService.generateAccessToken(userDetails);

        UserResponse userResponse = userMapper.toResponse(user);

        return JwtAuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(storedToken.getToken())
                .tokenType("Bearer")
                .user(userResponse)
                .build();
    }

    @Override
    @Transactional
    public void logout(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        refreshTokenRepository.deleteByUser(user);
    }

        @Override
        @Transactional
        public MessageResponse forgotPassword(ForgotPasswordRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        // Delete any existing reset token for this user before creating a new one
        // (user_id has a unique constraint — OneToOne relationship)
        passwordResetTokenRepository.findByUser(user)
                .ifPresent(passwordResetTokenRepository::delete);

        String resetToken = UUID.randomUUID().toString();
        PasswordResetToken token = PasswordResetToken.builder()
                .user(user)
                .token(resetToken)
                .expiryDate(Instant.now().plusSeconds(3600))
                .used(false)
                .build();
        passwordResetTokenRepository.save(token);

        emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), resetToken);

        return MessageResponse.builder()
                .message("Password reset link has been sent to your email.")
                .build();
        }

    @Override
    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {

        PasswordResetToken token = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset token"));

        if (token.isUsed()) {
            throw new BadRequestException("This reset token has already been used");
        }
        if (token.getExpiryDate().isBefore(Instant.now())) {
            throw new TokenExpiredException("Reset token has expired. Please request a new one.");
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        token.setUsed(true);
        passwordResetTokenRepository.save(token);

        // Invalidate existing sessions
        refreshTokenRepository.deleteByUser(user);

        return MessageResponse.builder()
                .message("Password has been reset successfully. Please log in with your new password.")
                .build();
    }

    @Override
    @Transactional
    public MessageResponse verifyEmail(String token) {

        EmailVerification verification = emailVerificationRepository.findByToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid verification token"));

        if (verification.isVerified()) {
            return MessageResponse.builder().message("Email already verified.").build();
        }
        if (verification.getExpiryDate().isBefore(Instant.now())) {
            throw new TokenExpiredException("Verification token has expired. Please request a new one.");
        }

        User user = verification.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);

        verification.setVerified(true);
        emailVerificationRepository.save(verification);

        return MessageResponse.builder()
                .message("Email verified successfully. You can now log in.")
                .build();
    }
    // AuthServiceImpl.java — add implementation

        @Override
        @Transactional
        public MessageResponse changePassword(Long userId, ChangePasswordRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                throw new BadRequestException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
                throw new BadRequestException("New password must be different from the current password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);

        // Invalidate all existing sessions — force re-login with new password
        refreshTokenRepository.deleteByUser(user);

        return MessageResponse.builder()
                .message("Password changed successfully. Please log in again.")
                .build();
        }
}