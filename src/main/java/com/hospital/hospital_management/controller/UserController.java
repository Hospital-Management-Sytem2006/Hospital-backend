package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.ToggleStatusRequest;
import com.hospital.hospital_management.dto.request.UpdateUserRolesRequest;
import com.hospital.hospital_management.dto.request.UserCreateRequest;
import com.hospital.hospital_management.dto.request.UserUpdateRequest;
import com.hospital.hospital_management.dto.response.UserManagementResponse;
import com.hospital.hospital_management.service.UserManagementService;
import com.hospital.hospital_management.util.ApiResponse;
import com.hospital.hospital_management.util.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Admin-only user + role assignment management")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserManagementService userManagementService;

    @PostMapping
    @Operation(summary = "Create a user with any role (Admin/Doctor/Nurse/...)")
    public ResponseEntity<ApiResponse<UserManagementResponse>> create(@Valid @RequestBody UserCreateRequest request) {
        UserManagementResponse response = userManagementService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user profile info")
    public ResponseEntity<ApiResponse<UserManagementResponse>> update(
            @PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", userManagementService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a user")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        userManagementService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserManagementResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("User retrieved", userManagementService.getById(id)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search users by keyword/role/status with pagination — use roleName=NURSE to list nurses")
    public ResponseEntity<ApiResponse<PageResponse<UserManagementResponse>>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        PageResponse<UserManagementResponse> response =
                PageResponse.from(userManagementService.search(keyword, roleName, enabled, pageable));

        return ResponseEntity.ok(ApiResponse.success("Search results", response));
    }

    @PatchMapping("/{id}/roles")
    @Operation(summary = "Replace a user's role assignments")
    public ResponseEntity<ApiResponse<UserManagementResponse>> updateRoles(
            @PathVariable Long id, @Valid @RequestBody UpdateUserRolesRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Roles updated successfully", userManagementService.updateRoles(id, request)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Enable or disable a user account")
    public ResponseEntity<ApiResponse<UserManagementResponse>> toggleStatus(
            @PathVariable Long id, @Valid @RequestBody ToggleStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Status updated successfully", userManagementService.toggleStatus(id, request)));
    }
    
}