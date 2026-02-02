package com.sumit.expense_splitter.controller;

import com.sumit.expense_splitter.entity.AuditLog;
import com.sumit.expense_splitter.service.AuditLogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditLogService auditLogService;

    public AuditController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping("/user/{userId}")
    public List<AuditLog> getUserAuditHistory(@PathVariable Long userId) {
        return auditLogService.getUserHistory(userId);
    }
}

