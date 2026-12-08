package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.response.PermissionResponse;

import java.util.List;

public interface PermissionService {
    List<PermissionResponse> getAll();
}