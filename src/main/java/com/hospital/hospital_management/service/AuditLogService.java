package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.response.AuditLogResponse;
import com.hospital.hospital_management.enums.AuditAction;
import com.hospital.hospital_management.util.PageResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface AuditLogService {
    PageResponse<AuditLogResponse> search(AuditAction action, String userKeyword, LocalDate date, Pageable pageable);
    void log(Long userId, AuditAction action, String entityName, Long entityId, String details, String ipAddress);
}