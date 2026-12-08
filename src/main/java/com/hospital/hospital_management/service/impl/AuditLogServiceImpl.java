package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.response.AuditLogResponse;
import com.hospital.hospital_management.entity.AuditLog;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.AuditAction;
import com.hospital.hospital_management.mapper.AuditLogMapper;
import com.hospital.hospital_management.repository.AuditLogRepository;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.service.AuditLogService;
import com.hospital.hospital_management.util.PageResponse;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final AuditLogMapper auditLogMapper;   // ✅ inject Mapper ដែលបាន generate

    @Override
    public PageResponse<AuditLogResponse> search(AuditAction action, String userKeyword, LocalDate date, Pageable pageable) {
        Specification<AuditLog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (action != null) {
                predicates.add(cb.equal(root.get("action"), action));
            }
            if (userKeyword != null && !userKeyword.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("user").get("username")), "%" + userKeyword.toLowerCase() + "%"));
            }
            if (date != null) {
                LocalDateTime start = date.atStartOfDay();
                LocalDateTime end = date.plusDays(1).atStartOfDay();
                predicates.add(cb.between(root.get("createdAt"), start, end));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<AuditLog> page = auditLogRepository.findAll(spec, pageable);
        return PageResponse.from(page.map(auditLogMapper::toResponse));   // ✅ ប្រើ Mapper
    }

    @Override
    public void log(Long userId, AuditAction action, String entityName, Long entityId, String details, String ipAddress) {
        User user = userId != null ? userRepository.findById(userId).orElse(null) : null;
        AuditLog entry = AuditLog.builder()
                .user(user)
                .action(action)
                .entityName(entityName)
                .entityId(entityId)
                .details(details)
                .ipAddress(ipAddress)
                .build();
        auditLogRepository.save(entry);
    }
}