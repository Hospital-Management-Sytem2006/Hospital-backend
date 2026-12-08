package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.response.AuditLogResponse;
import com.hospital.hospital_management.enums.AuditAction;
import com.hospital.hospital_management.service.AuditLogService;
import com.hospital.hospital_management.util.ApiResponse;
import com.hospital.hospital_management.util.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<AuditLogResponse>> search(
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) String user,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ApiResponse.success("Audit logs retrieved",
                auditLogService.search(action, user, date, pageable));
    }
}