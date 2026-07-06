package com.smartbank.service;

import com.smartbank.domain.AuditLog;
import com.smartbank.domain.DocumentRecord;
import com.smartbank.domain.LoanApplication;
import com.smartbank.dto.ApplicationDtos.ApplicationQueueRow;
import com.smartbank.dto.ApplicationDtos.ApplicationResponse;
import com.smartbank.dto.ApplicationDtos.ScoreBreakdown;
import com.smartbank.dto.AuditDtos.AuditLogResponse;
import com.smartbank.dto.DocumentDtos.DocumentResponse;
import com.smartbank.dto.InquiryDtos;
import com.smartbank.domain.DocumentStatus;
import com.smartbank.domain.Inquiry;
import com.smartbank.domain.Notification;
import com.smartbank.dto.NotificationDtos.NotificationResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DtoMapper {

    public ApplicationResponse toApplicationResponse(LoanApplication app) {
        ScoreBreakdown breakdown = app.getTotalScore() == null ? null : new ScoreBreakdown(
                app.getCreditHistoryPoints(),
                app.getDtiPoints(),
                app.getIncomeStabilityPoints(),
                app.getRelationshipPoints(),
                app.getTotalScore(),
                app.getDtiPercent(),
                app.getDecisionBand(),
                app.getDecisionReason(),
                app.getRulesVersion()
        );
        return new ApplicationResponse(
                app.getId(),
                app.getApplicant().getFullName(),
                app.getApplicant().getEmail(),
                app.getStatus(),
                app.getRequestedAmount(),
                app.getRequestedTenureMonths(),
                breakdown,
                app.getOfferAmount(),
                app.getOfferRateAnnualPercent(),
                app.getOfferTenureMonths(),
                app.getOfferStatus(),
                app.getOfficerNotes(),
                app.getEscalated(),
                app.getEscalatedAt(),
                app.getSubmittedAt(),
                app.getDocsVerifiedAt(),
                app.getScoredAt(),
                app.getDecidedAt(),
                app.getOfferRespondedAt(),
                app.getDisbursedAt()
        );
    }

    public ApplicationQueueRow toQueueRow(LoanApplication app, List<DocumentRecord> docs) {
        long verified = docs.stream().filter(d -> d.getStatus() == DocumentStatus.VERIFIED).count();
        return new ApplicationQueueRow(
                app.getId(),
                app.getApplicant().getFullName(),
                app.getTotalScore(),
                app.getDecisionBand(),
                app.getStatus(),
                verified,
                (long) docs.size(),
                app.getSubmittedAt()
        );
    }

    public DocumentResponse toDocumentResponse(DocumentRecord doc) {
        return new DocumentResponse(
                doc.getId(),
                doc.getType(),
                doc.getOriginalFileName(),
                doc.getStatus(),
                doc.getRejectionReason(),
                doc.getExpiryDate(),
                doc.getIssueDate(),
                doc.getNameOnDocument(),
                doc.getUploadedAt(),
                doc.getReviewedAt()
        );
    }

    public InquiryDtos.InquiryResponse toInquiryResponse(Inquiry inquiry) {
        String respondedByName = inquiry.getRespondedBy() != null
                ? inquiry.getRespondedBy().getFullName()
                : null;
        return new InquiryDtos.InquiryResponse(
                inquiry.getId(),
                inquiry.getApplication().getId(),
                inquiry.getTopic(),
                inquiry.getMessage(),
                inquiry.getResponse(),
                inquiry.getAnswered(),
                inquiry.getCreatedAt(),
                inquiry.getRespondedAt(),
                respondedByName
        );
    }

    public AuditLogResponse toAuditLogResponse(AuditLog log) {
        Long appId = log.getApplication() != null ? log.getApplication().getId() : null;
        return new AuditLogResponse(
                log.getId(),
                appId,
                log.getAction(),
                log.getDetail(),
                log.getActor(),
                log.getTimestamp()
        );
    }

    public NotificationResponse toNotificationResponse(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getApplication() != null ? n.getApplication().getId() : null,
                n.getMessage(),
                n.getRead(),
                n.getCreatedAt()
        );
    }
}
