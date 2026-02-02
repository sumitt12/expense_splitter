package com.sumit.expense_splitter.service;

import com.sumit.expense_splitter.entity.AuditLog;
import com.sumit.expense_splitter.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logAction(Long userId, String action, String details) {
        AuditLog log = new AuditLog(userId, action, details);
        auditLogRepository.save(log);
    }

    public List<AuditLog> getUserHistory(Long userId) {
        return auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}

