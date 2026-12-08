package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.ToggleStatusRequest;
import com.hospital.hospital_management.dto.request.UpdateUserRolesRequest;
import com.hospital.hospital_management.dto.request.UserCreateRequest;
import com.hospital.hospital_management.dto.request.UserUpdateRequest;
import com.hospital.hospital_management.dto.response.UserManagementResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserManagementService {
    UserManagementResponse create(UserCreateRequest request);
    UserManagementResponse update(Long id, UserUpdateRequest request);
    void delete(Long id);
    UserManagementResponse getById(Long id);
    Page<UserManagementResponse> search(String keyword, String roleName, Boolean enabled, Pageable pageable);
    UserManagementResponse updateRoles(Long id, UpdateUserRolesRequest request);
    UserManagementResponse toggleStatus(Long id, ToggleStatusRequest request);
}