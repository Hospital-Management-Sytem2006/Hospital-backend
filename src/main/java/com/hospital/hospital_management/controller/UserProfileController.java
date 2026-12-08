package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.ChangePasswordRequest;
import com.hospital.hospital_management.dto.request.UpdateProfileRequest;
import com.hospital.hospital_management.dto.response.UserResponse;
import com.hospital.hospital_management.service.UserProfileService;
import com.hospital.hospital_management.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;

    @GetMapping
    public ApiResponse<UserResponse> getMe() {
        return ApiResponse.success("Profile retrieved", userProfileService.getMe());
    }

    @PutMapping
    public ApiResponse<UserResponse> updateMe(@RequestBody UpdateProfileRequest request) {
        return ApiResponse.success("Profile updated", userProfileService.updateMe(request));
    }

    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userProfileService.changePassword(request);
        return ApiResponse.success("Password changed successfully", null);
    }

    @PostMapping("/avatar")
    public ApiResponse<UserResponse> uploadAvatar(@RequestParam("avatar") MultipartFile file) {
        return ApiResponse.success("Avatar updated", userProfileService.uploadAvatar(file));
    }
}