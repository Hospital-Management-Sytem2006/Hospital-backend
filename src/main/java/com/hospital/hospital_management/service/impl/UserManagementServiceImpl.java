package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.ToggleStatusRequest;
import com.hospital.hospital_management.dto.request.UpdateUserRolesRequest;
import com.hospital.hospital_management.dto.request.UserCreateRequest;
import com.hospital.hospital_management.dto.request.UserUpdateRequest;
import com.hospital.hospital_management.dto.response.UserManagementResponse;
import com.hospital.hospital_management.dto.response.UserResponse;
import com.hospital.hospital_management.entity.Role;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.RoleName;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.DuplicateResourceException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.UserManagementMapper;
import com.hospital.hospital_management.repository.RoleRepository;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.service.UserManagementService;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class UserManagementServiceImpl implements UserManagementService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserManagementMapper userManagementMapper;

    @Override
    public UserManagementResponse create(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        Set<Role> roles = resolveRoles(request.getRoleIds());

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .enabled(request.getEnabled() == null || request.getEnabled())
                .emailVerified(true)   // Admin-created accounts are pre-verified
                .roles(roles)
                .build();

        User saved = userRepository.save(user);
        return userManagementMapper.toResponse(saved);
    }

    @Override
    public UserManagementResponse update(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (!user.getEmail().equalsIgnoreCase(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());

        User updated = userRepository.save(user);
        return userManagementMapper.toResponse(updated);
    }

    @Override
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        boolean isAdmin = user.getRoles().stream().anyMatch(r -> r.getName() == RoleName.ADMIN);
        if (isAdmin && userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleName.ADMIN))
                .count() <= 1) {
            throw new BadRequestException("Cannot delete the last remaining Admin account");
        }

        userRepository.delete(user);
    }

    @Override
    public UserManagementResponse getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return userManagementMapper.toResponse(user);
    }

    @Override
    public Page<UserManagementResponse> search(String keyword, String roleName, Boolean enabled, Pageable pageable) {

        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("username")), like),
                        cb.like(cb.lower(root.get("fullName")), like),
                        cb.like(cb.lower(root.get("email")), like)
                ));
            }

            if (StringUtils.hasText(roleName)) {
                var rolesJoin = root.join("roles");
                predicates.add(cb.equal(rolesJoin.get("name"), RoleName.valueOf(roleName.toUpperCase())));
            }

            if (enabled != null) {
                predicates.add(cb.equal(root.get("enabled"), enabled));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return userRepository.findAll(spec, pageable).map(userManagementMapper::toResponse);
    }

    @Override
    public UserManagementResponse updateRoles(Long id, UpdateUserRolesRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        Set<Role> roles = resolveRoles(request.getRoleIds());
        user.setRoles(roles);

        User updated = userRepository.save(user);
        return userManagementMapper.toResponse(updated);
    }

    @Override
    public UserManagementResponse toggleStatus(Long id, ToggleStatusRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setEnabled(request.getEnabled());
        User updated = userRepository.save(user);
        return userManagementMapper.toResponse(updated);
    }

    private Set<Role> resolveRoles(Set<Long> roleIds) {
        Set<Role> roles = new HashSet<>(roleRepository.findAllById(roleIds));
        if (roles.size() != roleIds.size()) {
            throw new BadRequestException("One or more role IDs are invalid");
        }
        return roles;
    }
        
}