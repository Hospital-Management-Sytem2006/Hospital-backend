package com.hospital.hospital_management.security.jwt;

import com.hospital.hospital_management.config.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        AppProperties appProperties = new AppProperties();
        AppProperties.Jwt jwtProps = new AppProperties.Jwt();
        jwtProps.setSecret("TestSecretKeyForUnitTestingPurposesOnly1234567890AbCdEfGh");
        jwtProps.setAccessTokenExpirationMs(900000);       // 15 min
        jwtProps.setRefreshTokenExpirationMs(604800000);   // 7 days
        appProperties.setJwt(jwtProps);

        jwtService = new JwtService(appProperties);

        userDetails = new User("testuser", "password", java.util.List.of());
    }

    @Test
    void generateAccessToken_shouldContainCorrectUsername() {
        String token = jwtService.generateAccessToken(userDetails);

        String extractedUsername = jwtService.extractUsername(token);

        assertThat(extractedUsername).isEqualTo("testuser");
    }

    @Test
    void isTokenValid_shouldReturnTrue_forFreshlyGeneratedToken() {
        String token = jwtService.generateAccessToken(userDetails);

        boolean isValid = jwtService.isTokenValid(token, userDetails);

        assertThat(isValid).isTrue();
    }

    @Test
    void isTokenValid_shouldReturnFalse_whenUsernameDoesNotMatch() {
        String token = jwtService.generateAccessToken(userDetails);
        UserDetails differentUser = new User("otheruser", "password", java.util.List.of());

        boolean isValid = jwtService.isTokenValid(token, differentUser);

        assertThat(isValid).isFalse();
    }

    @Test
    void isTokenExpired_shouldReturnFalse_forFreshToken() {
        String token = jwtService.generateAccessToken(userDetails);

        assertThat(jwtService.isTokenExpired(token)).isFalse();
    }

    @Test
    void validateTokenStructure_shouldReturnFalse_forMalformedToken() {
        boolean isValid = jwtService.validateTokenStructure("this.is.not.a.valid.jwt");

        assertThat(isValid).isFalse();
    }

    @Test
    void extractExpiration_shouldReturnFutureDate_forFreshToken() {
        String token = jwtService.generateAccessToken(userDetails);

        java.util.Date expiration = jwtService.extractExpiration(token);

        assertThat(expiration).isAfter(new java.util.Date());
    }
}