package com.company.crm.aspect;

import com.company.crm.dto.ApiResponse;
import com.company.crm.entity.AuditLog;
import com.company.crm.enums.AuditAction;
import com.company.crm.repository.AuditLogRepository;
import com.company.crm.security.EmployeePrincipal;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {
    private static final Logger AUDIT_LOGGER = LoggerFactory.getLogger("AUDIT");

    private final AuditLogRepository auditLogRepository;
    private final HttpServletRequest request;
    private final ObjectMapper objectMapper;

    @Around("within(com.company.crm.controller..*)")
    public Object audit(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();

        String endpoint = request.getRequestURI();
        if (endpoint.startsWith("/api/auth")) {
            return result;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication == null ? "anonymous" : authentication.getName();
        String role = role(authentication);
        String method = request.getMethod();
        String table = tableName(joinPoint, endpoint);
        AuditAction action = action(method);
        String entityId = entityId(result, endpoint);
        String details = details(result);

        AuditLog auditLog = AuditLog.builder()
                .username(username)
                .tableName(table)
                .action(action.name())
                .httpMethod(method)
                .endpoint(endpoint)
                .entityId(entityId)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();
        auditLogRepository.save(auditLog);

        AUDIT_LOGGER.info("[{}] [{}] [{}] [{}] [{}] -> Table: {} | Action: {} | EntityId: {} | Details: {}",
                auditLog.getTimestamp(), username, role, method, endpoint, table, action, entityId, details);
        return result;
    }

    private String role(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof EmployeePrincipal principal) {
            return principal.getRole().name();
        }
        return "ANONYMOUS";
    }

    private AuditAction action(String httpMethod) {
        return switch (httpMethod) {
            case "POST" -> AuditAction.CREATE;
            case "GET" -> AuditAction.READ;
            case "DELETE" -> AuditAction.DELETE;
            default -> AuditAction.UPDATE;
        };
    }

    private String tableName(ProceedingJoinPoint joinPoint, String endpoint) {
        if (endpoint.contains("/employees")) {
            return "employees";
        }
        if (endpoint.contains("/customers")) {
            return "customers";
        }
        if (endpoint.contains("/advertisements") || endpoint.contains("/sales")) {
            return "advertisements";
        }
        if (endpoint.contains("/stats")) {
            return "statistics";
        }
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        return method.getDeclaringClass().getSimpleName().replace("Controller", "").toLowerCase(Locale.ROOT);
    }

    private String entityId(Object result, String endpoint) {
        try {
            Object data = result instanceof ApiResponse<?> response ? response.data() : result;
            Method idMethod = data == null ? null : data.getClass().getMethod("id");
            return idMethod == null ? pathId(endpoint) : String.valueOf(idMethod.invoke(data));
        } catch (Exception ignored) {
            return pathId(endpoint);
        }
    }

    private String pathId(String endpoint) {
        String[] parts = endpoint.split("/");
        for (int i = parts.length - 1; i >= 0; i--) {
            if (parts[i].matches("\\d+")) {
                return parts[i];
            }
        }
        return null;
    }

    private String details(Object result) {
        try {
            Object data = result instanceof ApiResponse<?> response ? response.data() : result;
            return objectMapper.writeValueAsString(data);
        } catch (Exception ex) {
            log.debug("Unable to serialize audit details", ex);
            return "{}";
        }
    }
}
