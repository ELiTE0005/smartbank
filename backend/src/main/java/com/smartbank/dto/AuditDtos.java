package com.smartbank.dto;

import java.time.Instant;

public class AuditDtos {

    public record AuditLogResponse(
            Long id,
            Long applicationId,
            String action,
            String detail,
            String actor,
            Instant timestamp
    ) {}
}
