package com.bankms.service;

import com.bankms.domain.AuditLog;
import com.bankms.domain.User;
import com.bankms.dto.AuditLogResponse;
import com.bankms.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public void record(User user, String action, String status, String details) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setAction(action);
        log.setStatus(status);
        log.setDetails(details);
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> recentLogs() {
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .map(log -> new AuditLogResponse(
                        log.getId(),
                        log.getUser() != null ? log.getUser().getUsername() : null,
                        log.getAction(),
                        log.getStatus(),
                        log.getDetails(),
                        log.getCreatedAt()
                ))
                .toList();
    }
}
