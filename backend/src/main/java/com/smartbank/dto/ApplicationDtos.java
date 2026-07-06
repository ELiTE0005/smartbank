package com.smartbank.dto;

import com.smartbank.domain.ApplicationStatus;
import com.smartbank.domain.DecisionBand;
import com.smartbank.domain.EmploymentType;
import com.smartbank.domain.OfferStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public class ApplicationDtos {

    public record ApplicationCreateRequest(
            @NotNull @DecimalMin("1") BigDecimal requestedAmount,
            @NotNull @Min(3) @Max(360) Integer requestedTenureMonths,
            @NotNull EmploymentType employmentType,
            @NotNull @Min(0) Integer tenureMonths,
            @NotNull @DecimalMin("0.01") BigDecimal grossMonthlyIncome,
            @NotNull @DecimalMin("0") BigDecimal existingMonthlyEmi,
            @NotNull @Min(300) @Max(900) Integer bureauScore,
            @NotNull Boolean hasRecentDefault,
            @NotNull Boolean watchlistFlag,
            @NotNull Boolean fraudFlag,
            @NotNull Boolean existingCustomer,
            @NotNull @Min(0) Integer relationshipYears,
            @NotNull Boolean missedPaymentHistory,
            @NotNull Boolean secured,
            Integer ltvPercent
    ) {}

    public record ScoreBreakdown(
            Integer creditHistoryPoints,
            Integer dtiPoints,
            Integer incomeStabilityPoints,
            Integer relationshipPoints,
            Integer totalScore,
            Double dtiPercent,
            DecisionBand decisionBand,
            String decisionReason,
            String rulesVersion
    ) {}

    public record ApplicationResponse(
            Long id,
            String applicantName,
            String applicantEmail,
            ApplicationStatus status,
            BigDecimal requestedAmount,
            Integer requestedTenureMonths,
            ScoreBreakdown scoreBreakdown,
            BigDecimal offerAmount,
            Double offerRateAnnualPercent,
            Integer offerTenureMonths,
            OfferStatus offerStatus,
            String officerNotes,
            Boolean escalated,
            Instant escalatedAt,
            Instant submittedAt,
            Instant docsVerifiedAt,
            Instant scoredAt,
            Instant decidedAt,
            Instant offerRespondedAt,
            Instant disbursedAt
    ) {}

    public record OfficerDecisionRequest(
            @NotBlank String decision,
            String officerNotes,
            BigDecimal adjustedAmount,
            Double adjustedRateAnnualPercent,
            Integer adjustedTenureMonths
    ) {}

    public record OfferActionRequest(
            @NotNull Boolean accept
    ) {}

    public record TurnaroundStage(String stage, Double avgDays) {}

    public record ApplicationQueueRow(
            Long id,
            String applicantName,
            Integer totalScore,
            DecisionBand decisionBand,
            ApplicationStatus status,
            Long documentsVerifiedCount,
            Long documentsTotalCount,
            Instant submittedAt
    ) {}

    public record AnalyticsSummary(
            long total,
            long docsPending,
            long underReview,
            long approved,
            long rejected,
            long disbursed,
            double approvalRatePct,
            double avgScore,
            double avgDaysToDecision
    ) {}
}
