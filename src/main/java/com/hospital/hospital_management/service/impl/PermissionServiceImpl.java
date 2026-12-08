package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.response.PermissionResponse;
import com.hospital.hospital_management.mapper.PermissionMapper;
import com.hospital.hospital_management.repository.PermissionRepository;
import com.hospital.hospital_management.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    @Override
    public List<PermissionResponse> getAll() {
        return permissionRepository.findAll().stream()
                .map(permissionMapper::toResponse)
                .sorted((a, b) -> a.getName().compareTo(b.getName()))
                .toList();
    }
}