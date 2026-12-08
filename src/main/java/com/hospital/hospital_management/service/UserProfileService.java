package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.ChangePasswordRequest;
import com.hospital.hospital_management.dto.request.UpdateProfileRequest;
import com.hospital.hospital_management.dto.response.UserResponse;
import org.springframework.web.multipart.MultipartFile;

public interface UserProfileService {
    UserResponse getMe();
    UserResponse updateMe(UpdateProfileRequest request);
    void changePassword(ChangePasswordRequest request);
    UserResponse uploadAvatar(MultipartFile file);
}