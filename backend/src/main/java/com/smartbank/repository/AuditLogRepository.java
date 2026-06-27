package com.smartbank.repository;

import com.smartbank.domain.AuditLog;
import com.smartbank.domain.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByApplicationOrderByTimestampAsc(LoanApplication application);
}
