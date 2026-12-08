package com.hospital.hospital_management.repository;

import com.hospital.hospital_management.entity.PasswordResetToken;
import com.hospital.hospital_management.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    Optional<PasswordResetToken> findByUser(User user);   // ← បន្ថែម
}