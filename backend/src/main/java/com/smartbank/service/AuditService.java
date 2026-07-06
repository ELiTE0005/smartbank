package com.smartbank.service;

import com.smartbank.domain.AuditLog;
import com.smartbank.domain.LoanApplication;
import com.smartbank.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(LoanApplication application, String action, String detail, String actor) {
        auditLogRepository.save(new AuditLog(application, action, detail, actor));
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getForApplication(LoanApplication application) {
        return auditLogRepository.findByApplicationOrderByTimestampAsc(application);
    }
}
