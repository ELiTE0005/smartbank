package com.smartbank.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public class InquiryDtos {

    public record InquiryCreateRequest(
            @NotBlank String topic,
            @NotBlank String message
    ) {}

    public record InquiryResponseRequest(
            @NotBlank String response
    ) {}

    public record InquiryResponse(
            Long id,
            Long applicationId,
            String topic,
            String message,
            String response,
            Boolean answered,
            Instant createdAt,
            Instant respondedAt,
            String respondedByName
    ) {}
}
