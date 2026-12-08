package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.RoleRequest;
import com.hospital.hospital_management.dto.request.UpdateRolePermissionsRequest;
import com.hospital.hospital_management.dto.response.RoleResponse;
import com.hospital.hospital_management.entity.Permission;
import com.hospital.hospital_management.entity.Role;
import com.hospital.hospital_management.enums.RoleName;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.DuplicateResourceException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.RoleMapper;
import com.hospital.hospital_management.repository.PermissionRepository;
import com.hospital.hospital_management.repository.RoleRepository;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.service.RoleService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final RoleMapper roleMapper;

    @Override
    public List<RoleResponse> getAll() {
        return roleRepository.findAll().stream()
                .map(this::toResponseWithCount)
                .toList();
    }

    @Override
    public RoleResponse getById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
        return toResponseWithCount(role);
    }

    @Override
    public RoleResponse create(RoleRequest request) {
        RoleName roleName;
        try {
            roleName = RoleName.valueOf(request.getName().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role name: " + request.getName());
        }

        if (roleRepository.findByName(roleName).isPresent()) {
            throw new DuplicateResourceException("Role already exists: " + roleName);
        }

        Role role = Role.builder()
                .name(roleName)
                .description(request.getDescription())
                .permissions(new HashSet<>())
                .build();

        Role saved = roleRepository.save(role);
        return toResponseWithCount(saved);
    }

    @Override
    public RoleResponse update(Long id, RoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));

        role.setDescription(request.getDescription());
        Role updated = roleRepository.save(role);
        return toResponseWithCount(updated);
    }

    @Override
    public void delete(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));

        long usersWithRole = userRepository.countByRoleId(id);
        if (usersWithRole > 0) {
            throw new BadRequestException(
                    "Cannot delete role — it is currently assigned to " + usersWithRole + " user(s)");
        }

        roleRepository.delete(role);
    }

    @Override
    public RoleResponse updatePermissions(Long id, UpdateRolePermissionsRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));

        Set<Permission> permissions = new HashSet<>(permissionRepository.findAllById(request.getPermissionIds()));
        if (permissions.size() != request.getPermissionIds().size()) {
            throw new BadRequestException("One or more permission IDs are invalid");
        }

        role.setPermissions(permissions);
        Role updated = roleRepository.save(role);
        return toResponseWithCount(updated);
    }

    private RoleResponse toResponseWithCount(Role role) {
        RoleResponse response = roleMapper.toResponse(role);
        response.setUserCount(userRepository.countByRoleId(role.getId()));
        return response;
    }
}