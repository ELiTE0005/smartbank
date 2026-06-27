package com.smartbank.repository;

import com.smartbank.domain.DocumentRecord;
import com.smartbank.domain.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentRecordRepository extends JpaRepository<DocumentRecord, Long> {
    List<DocumentRecord> findByApplicationOrderByUploadedAtDesc(LoanApplication application);
    Optional<DocumentRecord> findFirstByFileHashAndApplicationNot(String fileHash, LoanApplication application);
}
