package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.RoleRequest;
import com.hospital.hospital_management.dto.request.UpdateRolePermissionsRequest;
import com.hospital.hospital_management.dto.response.RoleResponse;

import java.util.List;

public interface RoleService {
    List<RoleResponse> getAll();
    RoleResponse getById(Long id);
    RoleResponse create(RoleRequest request);
    RoleResponse update(Long id, RoleRequest request);
    void delete(Long id);
    RoleResponse updatePermissions(Long id, UpdateRolePermissionsRequest request);
}