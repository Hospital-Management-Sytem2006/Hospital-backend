package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.config.AppProperties;
import com.hospital.hospital_management.entity.LoginAttempt;
import com.hospital.hospital_management.exception.RateLimitExceededException;
import com.hospital.hospital_management.repository.LoginAttemptRepository;
import com.hospital.hospital_management.service.LoginAttemptService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Transactional
public class LoginAttemptServiceImpl implements LoginAttemptService {

    private final LoginAttemptRepository loginAttemptRepository;
    private final AppProperties appProperties;

    @Override
    public void checkNotLocked(String identifier) {
        loginAttemptRepository.findByIdentifier(identifier).ifPresent(attempt -> {
            if (attempt.getLockedUntil() != null && attempt.getLockedUntil().isAfter(LocalDateTime.now())) {
                long minutesLeft = ChronoUnit.MINUTES.between(LocalDateTime.now(), attempt.getLockedUntil()) + 1;
                throw new RateLimitExceededException(
                        "Too many failed login attempts. Please try again in " + minutesLeft + " minute(s).");
            }
        });
    }

    @Override
    public void recordFailure(String identifier, String ipAddress) {
        LoginAttempt attempt = loginAttemptRepository.findByIdentifier(identifier)
                .orElse(LoginAttempt.builder().identifier(identifier).failedCount(0).build());

        attempt.setIpAddress(ipAddress);
        attempt.setFailedCount(attempt.getFailedCount() + 1);
        attempt.setLastAttemptAt(LocalDateTime.now());

        int maxAttempts = appProperties.getSecurity().getMaxLoginAttempts();
        if (attempt.getFailedCount() >= maxAttempts) {
            int lockoutMinutes = appProperties.getSecurity().getLockoutDurationMinutes();
            attempt.setLockedUntil(LocalDateTime.now().plusMinutes(lockoutMinutes));
        }

        loginAttemptRepository.save(attempt);
    }

    @Override
    public void recordSuccess(String identifier) {
        loginAttemptRepository.findByIdentifier(identifier)
                .ifPresent(loginAttemptRepository::delete);
    }
}