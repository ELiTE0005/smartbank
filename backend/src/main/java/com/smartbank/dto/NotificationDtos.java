package com.smartbank.dto;

import java.time.Instant;

public class NotificationDtos {

    public record NotificationResponse(
            Long id,
            Long applicationId,
            String message,
            Boolean read,
            Instant createdAt
    ) {}
}
