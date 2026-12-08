package com.hospital.hospital_management.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.hospital_management.annotation.Auditable;
import com.hospital.hospital_management.entity.AuditLog;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.repository.AuditLogRepository;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.security.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    @AfterReturning(pointcut = "@annotation(com.hospital.hospital_management.annotation.Auditable)", returning = "result")
    public void logAfterSuccess(JoinPoint joinPoint, Object result) {
        try {
            Auditable auditable = extractAnnotation(joinPoint);
            if (auditable == null) return;

            saveAuditLog(auditable, extractEntityId(result, joinPoint), buildDetails(joinPoint, result, null));
        } catch (Exception e) {
            log.error("Failed to write audit log: {}", e.getMessage());
        }
    }

    @AfterThrowing(pointcut = "@annotation(com.hospital.hospital_management.annotation.Auditable)", throwing = "ex")
    public void logAfterFailure(JoinPoint joinPoint, Throwable ex) {
        try {
            Auditable auditable = extractAnnotation(joinPoint);
            if (auditable == null) return;

            saveAuditLog(auditable, null, buildDetails(joinPoint, null, ex));
        } catch (Exception e) {
            log.error("Failed to write audit log (failure path): {}", e.getMessage());
        }
    }

    private Auditable extractAnnotation(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        return method.getAnnotation(Auditable.class);
    }

    private Long extractEntityId(Object result, JoinPoint joinPoint) {
        try {
            if (result != null) {
                Method getIdMethod = result.getClass().getMethod("getId");
                Object id = getIdMethod.invoke(result);
                if (id instanceof Long l) return l;
            }
        } catch (Exception ignored) {
            // result has no getId() — try first Long argument instead
        }

        for (Object arg : joinPoint.getArgs()) {
            if (arg instanceof Long l) return l;
        }
        return null;
    }

    private String buildDetails(JoinPoint joinPoint, Object result, Throwable ex) {
        try {
            String methodName = joinPoint.getSignature().getName();
            if (ex != null) {
                return "Method: " + methodName + " | FAILED | Error: " + ex.getMessage();
            }
            return "Method: " + methodName + " | SUCCESS";
        } catch (Exception e) {
            return "Audit detail unavailable";
        }
    }

    private void saveAuditLog(Auditable auditable, Long entityId, String details) {
        User currentUser = getCurrentUser();
        String ipAddress = getClientIp();

        AuditLog auditLog = AuditLog.builder()
                .user(currentUser)
                .action(auditable.action())
                .entityName(auditable.entityName())
                .entityId(entityId)
                .details(details)
                .ipAddress(ipAddress)
                .build();

        auditLogRepository.save(auditLog);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userRepository.findById(userDetails.getId()).orElse(null);
        }
        return null;
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) return "SYSTEM";

            HttpServletRequest request = attributes.getRequest();
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isBlank()) {
                return xForwardedFor.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }
}