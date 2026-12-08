package com.hospital.hospital_management.service;

public interface LoginAttemptService {

    void checkNotLocked(String identifier);

    void recordFailure(String identifier, String ipAddress);

    void recordSuccess(String identifier);
}