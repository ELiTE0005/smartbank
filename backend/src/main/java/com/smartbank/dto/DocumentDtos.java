package com.smartbank.dto;

import com.smartbank.domain.DocumentStatus;
import com.smartbank.domain.DocumentType;

import java.time.Instant;
import java.time.LocalDate;

public class DocumentDtos {

    public record DocumentResponse(
            Long id,
            DocumentType type,
            String originalFileName,
            DocumentStatus status,
            String rejectionReason,
            LocalDate expiryDate,
            LocalDate issueDate,
            String nameOnDocument,
            Instant uploadedAt,
            Instant reviewedAt
    ) {}
}
