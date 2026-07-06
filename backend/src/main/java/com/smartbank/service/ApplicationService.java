package com.smartbank.service;

import com.smartbank.domain.*;
import com.smartbank.dto.ApplicationDtos.*;
import com.smartbank.exception.BadRequestException;
import com.smartbank.exception.ResourceNotFoundException;
import com.smartbank.repository.DocumentRecordRepository;
import com.smartbank.repository.LoanApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private static final double STANDARD_ANNUAL_RATE_PERCENT = 13.0;
    private static final double RELATIONSHIP_DISCOUNT_PERCENT = 1.5;
    private static final double SECURED_DISCOUNT_PERCENT = 1.0;
    private static final double FLOOR_RATE_PERCENT = 8.0;

    private final LoanApplicationRepository applicationRepository;
    private final DocumentRecordRepository documentRecordRepository;
    private final CreditScoringService creditScoringService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public ApplicationService(
            LoanApplicationRepository applicationRepository,
            DocumentRecordRepository documentRecordRepository,
            CreditScoringService creditScoringService,
            AuditService auditService,
            NotificationService notificationService) {
        this.applicationRepository = applicationRepository;
        this.documentRecordRepository = documentRecordRepository;
        this.creditScoringService = creditScoringService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Transactional
    public LoanApplication createApplication(User applicant, ApplicationCreateRequest req) {
        LoanApplication app = new LoanApplication();
        app.setApplicant(applicant);
        app.setRequestedAmount(req.requestedAmount());
        app.setRequestedTenureMonths(req.requestedTenureMonths());
        app.setEmploymentType(req.employmentType());
        app.setTenureMonths(req.tenureMonths());
        app.setGrossMonthlyIncome(req.grossMonthlyIncome());
        app.setExistingMonthlyEmi(req.existingMonthlyEmi());
        app.setBureauScore(req.bureauScore());
        app.setHasRecentDefault(req.hasRecentDefault());
        app.setWatchlistFlag(req.watchlistFlag());
        app.setFraudFlag(req.fraudFlag());
        app.setExistingCustomer(req.existingCustomer());
        app.setRelationshipYears(req.relationshipYears());
        app.setMissedPaymentHistory(req.missedPaymentHistory());
        app.setSecured(req.secured());
        app.setLtvPercent(req.ltvPercent());
        app.setStatus(ApplicationStatus.DOCS_PENDING);

        app = applicationRepository.save(app);
        auditService.log(app, "SUBMITTED", "Application submitted by " + applicant.getEmail(), applicant.getEmail());
        notificationService.notify(applicant, app, "Application #" + app.getId() + " submitted. Please upload required documents.");
        return app;
    }

    public Set<DocumentType> requiredDocumentTypes(LoanApplication app) {
        Set<DocumentType> types = new LinkedHashSet<>();
        types.add(DocumentType.ID_PROOF);
        types.add(DocumentType.ADDRESS_PROOF);
        types.add(DocumentType.PAN_TAX_ID);
        types.add(DocumentType.BANK_STATEMENT);

        boolean selfEmployed = app.getEmploymentType() == EmploymentType.SELF_EMPLOYED_AUDITED
                || app.getEmploymentType() == EmploymentType.SELF_EMPLOYED_UNVERIFIABLE;

        if (selfEmployed) {
            types.add(DocumentType.AUDITED_FINANCIALS);
            types.add(DocumentType.BUSINESS_REGISTRATION);
        } else {
            types.add(DocumentType.PAYSLIPS);
            types.add(DocumentType.EMPLOYMENT_LETTER);
        }

        if (Boolean.TRUE.equals(app.getSecured())) {
            types.add(DocumentType.COLLATERAL_DOCS);
        }
        return types;
    }

    /** Called after every document verification outcome to see if the application can move past the docs stage. */
    @Transactional
    public void checkDocumentsComplete(LoanApplication app) {
        if (app.getStatus() != ApplicationStatus.DOCS_PENDING) {
            return;
        }
        Set<DocumentType> required = requiredDocumentTypes(app);
        List<DocumentRecord> docs = documentRecordRepository.findByApplicationOrderByUploadedAtDesc(app);

        Set<DocumentType> verifiedTypes = docs.stream()
                .filter(d -> d.getStatus() == DocumentStatus.VERIFIED)
                .map(DocumentRecord::getType)
                .collect(Collectors.toSet());

        if (verifiedTypes.containsAll(required)) {
            app.setStatus(ApplicationStatus.DOCS_VERIFIED);
            app.setDocsVerifiedAt(Instant.now());
            applicationRepository.save(app);
            auditService.log(app, "DOCS_VERIFIED", "All required documents verified", "SYSTEM");
            notificationService.notify(app.getApplicant(), app, "All documents verified. Moving to credit scoring.");
            scoreAndRoute(app);
        }
    }

    @Transactional
    public void scoreAndRoute(LoanApplication app) {
        creditScoringService.score(app);
        app.setScoredAt(Instant.now());

        switch (app.getDecisionBand()) {
            case AUTO_APPROVE -> {
                app.setStatus(ApplicationStatus.APPROVED);
                app.setDecidedAt(Instant.now());
                generateOffer(app, app.getRequestedAmount(), app.getRequestedTenureMonths());
                auditService.log(app, "AUTO_APPROVED", app.getDecisionReason(), "SYSTEM");
                notificationService.notify(app.getApplicant(), app, "Congratulations - your application was auto-approved. Review your offer.");
            }
            case CONDITIONAL_APPROVE, MANUAL_REVIEW -> {
                app.setStatus(ApplicationStatus.OFFICER_REVIEW);
                auditService.log(app, "ROUTED_TO_OFFICER", "Score " + app.getTotalScore() + " (" + app.getDecisionBand() + "): " + app.getDecisionReason(), "SYSTEM");
                notificationService.notify(app.getApplicant(), app, "Your application is under loan officer review.");
            }
            case AUTO_REJECT -> {
                app.setStatus(ApplicationStatus.REJECTED);
                app.setDecidedAt(Instant.now());
                auditService.log(app, "AUTO_REJECTED", app.getDecisionReason(), "SYSTEM");
                notificationService.notify(app.getApplicant(), app, "Your application was not approved: " + app.getDecisionReason());
            }
        }
        applicationRepository.save(app);
    }

    private void generateOffer(LoanApplication app, BigDecimal amount, int tenureMonths) {
        double rate = STANDARD_ANNUAL_RATE_PERCENT;
        boolean goodRelationship = Boolean.TRUE.equals(app.getExistingCustomer())
                && app.getRelationshipYears() != null && app.getRelationshipYears() >= 2
                && !Boolean.TRUE.equals(app.getMissedPaymentHistory());
        if (goodRelationship) {
            rate -= RELATIONSHIP_DISCOUNT_PERCENT;
        }
        if (Boolean.TRUE.equals(app.getSecured())) {
            rate -= SECURED_DISCOUNT_PERCENT;
        }
        rate = Math.max(rate, FLOOR_RATE_PERCENT);

        app.setOfferAmount(amount);
        app.setOfferRateAnnualPercent(rate);
        app.setOfferTenureMonths(tenureMonths);
        app.setOfferStatus(OfferStatus.PENDING_CUSTOMER);
    }

    @Transactional
    public LoanApplication officerDecide(Long applicationId, User officer, OfficerDecisionRequest req) {
        LoanApplication app = getOrThrow(applicationId);
        if (app.getStatus() != ApplicationStatus.OFFICER_REVIEW) {
            throw new BadRequestException("Application is not awaiting officer review");
        }

        String decision = req.decision().toUpperCase(Locale.ROOT);
        app.setOfficerNotes(req.officerNotes());
        app.setDecidedBy(officer);
        app.setDecidedAt(Instant.now());

        if (decision.equals("APPROVE")) {
            BigDecimal amount = req.adjustedAmount() != null ? req.adjustedAmount() : app.getRequestedAmount();
            int tenure = req.adjustedTenureMonths() != null ? req.adjustedTenureMonths() : app.getRequestedTenureMonths();
            generateOffer(app, amount, tenure);
            if (req.adjustedRateAnnualPercent() != null) {
                app.setOfferRateAnnualPercent(req.adjustedRateAnnualPercent());
            }
            app.setStatus(ApplicationStatus.APPROVED);
            auditService.log(app, "OFFICER_APPROVED", "Approved by " + officer.getEmail() + (req.officerNotes() != null ? " - " + req.officerNotes() : ""), officer.getEmail());
            notificationService.notify(app.getApplicant(), app, "Your application was approved by a loan officer. Review your offer.");
        } else if (decision.equals("REJECT")) {
            app.setStatus(ApplicationStatus.REJECTED);
            auditService.log(app, "OFFICER_REJECTED", "Rejected by " + officer.getEmail() + (req.officerNotes() != null ? " - " + req.officerNotes() : ""), officer.getEmail());
            notificationService.notify(app.getApplicant(), app, "Your application was rejected by a loan officer." + (req.officerNotes() != null ? " Reason: " + req.officerNotes() : ""));
        } else {
            throw new BadRequestException("Unknown decision: " + req.decision());
        }

        return applicationRepository.save(app);
    }

    @Transactional
    public LoanApplication respondToOffer(Long applicationId, User customer, boolean accept) {
        LoanApplication app = getOrThrow(applicationId);
        if (!app.getApplicant().getId().equals(customer.getId())) {
            throw new BadRequestException("Not your application");
        }
        if (app.getOfferStatus() != OfferStatus.PENDING_CUSTOMER) {
            throw new BadRequestException("No pending offer to respond to");
        }
        app.setOfferRespondedAt(Instant.now());
        if (accept) {
            app.setOfferStatus(OfferStatus.ACCEPTED);
            app.setStatus(ApplicationStatus.OFFER_ACCEPTED);
            auditService.log(app, "OFFER_ACCEPTED", "Customer accepted offer", customer.getEmail());
            notificationService.notify(app.getApplicant(), app, "Offer accepted. Disbursement is being processed.");
        } else {
            app.setOfferStatus(OfferStatus.DECLINED);
            app.setStatus(ApplicationStatus.OFFER_DECLINED);
            auditService.log(app, "OFFER_DECLINED", "Customer declined offer", customer.getEmail());
            notificationService.notify(app.getApplicant(), app, "You declined your loan offer.");
        }
        return applicationRepository.save(app);
    }

    @Transactional
    public LoanApplication markDisbursed(Long applicationId, User officer) {
        LoanApplication app = getOrThrow(applicationId);
        if (app.getStatus() != ApplicationStatus.OFFER_ACCEPTED) {
            throw new BadRequestException("Application is not in OFFER_ACCEPTED state");
        }
        app.setStatus(ApplicationStatus.DISBURSED);
        app.setDisbursedAt(Instant.now());
        auditService.log(app, "DISBURSED", "Funds disbursed by " + officer.getEmail(), officer.getEmail());
        notificationService.notify(app.getApplicant(), app, "Funds disbursed. Your loan is now active.");
        return applicationRepository.save(app);
    }

    @Transactional
    public LoanApplication escalate(Long applicationId, User officer) {
        LoanApplication app = getOrThrow(applicationId);
        if (app.getStatus() != ApplicationStatus.OFFICER_REVIEW) {
            throw new BadRequestException("Only applications under OFFICER_REVIEW can be escalated");
        }
        app.setEscalated(true);
        app.setEscalatedAt(Instant.now());
        app = applicationRepository.save(app);
        auditService.log(app, "ESCALATED", "Escalated for senior review by " + officer.getEmail(), officer.getEmail());
        notificationService.notify(app.getApplicant(), app, "Your application has been escalated for senior review.");
        return app;
    }

    public LoanApplication getOrThrow(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application " + id + " not found"));
    }

    public List<LoanApplication> getForApplicant(User applicant) {
        return applicationRepository.findByApplicantOrderBySubmittedAtDesc(applicant);
    }

    public List<LoanApplication> getQueue() {
        return applicationRepository.findAllByOrderBySubmittedAtDesc();
    }

    public List<LoanApplication> getQueueByStatus(ApplicationStatus status) {
        return applicationRepository.findByStatusOrderBySubmittedAtDesc(status);
    }

    public List<LoanApplication> searchQueue(String query) {
        return applicationRepository.searchQueue(query);
    }

    public AnalyticsSummary getAnalyticsSummary() {
        List<LoanApplication> all = applicationRepository.findAll();
        long total = all.size();
        long docsPending = all.stream().filter(a ->
                a.getStatus() == ApplicationStatus.DOCS_PENDING ||
                a.getStatus() == ApplicationStatus.DOCS_VERIFIED).count();
        long underReview = all.stream().filter(a ->
                a.getStatus() == ApplicationStatus.OFFICER_REVIEW).count();
        long approved = all.stream().filter(a ->
                a.getStatus() == ApplicationStatus.APPROVED ||
                a.getStatus() == ApplicationStatus.OFFER_ACCEPTED ||
                a.getStatus() == ApplicationStatus.DISBURSED).count();
        long rejected = all.stream().filter(a ->
                a.getStatus() == ApplicationStatus.REJECTED ||
                a.getStatus() == ApplicationStatus.OFFER_DECLINED).count();
        long disbursed = all.stream().filter(a ->
                a.getStatus() == ApplicationStatus.DISBURSED).count();

        double approvalRate = total > 0 ? Math.round((double) approved / total * 1000) / 10.0 : 0.0;
        double avgScore = all.stream()
                .filter(a -> a.getTotalScore() != null)
                .mapToInt(LoanApplication::getTotalScore)
                .average().orElse(0.0);
        avgScore = Math.round(avgScore * 10) / 10.0;

        double avgDays = all.stream()
                .filter(a -> a.getSubmittedAt() != null && a.getDecidedAt() != null)
                .mapToDouble(a -> Duration.between(a.getSubmittedAt(), a.getDecidedAt()).toMinutes() / (60.0 * 24.0))
                .average().orElse(0.0);
        avgDays = Math.round(avgDays * 100) / 100.0;

        return new AnalyticsSummary(total, docsPending, underReview, approved, rejected, disbursed,
                approvalRate, avgScore, avgDays);
    }

    public List<TurnaroundStage> getTurnaroundAnalytics() {
        List<LoanApplication> all = applicationRepository.findAll();
        return List.of(
                stage("Document Upload & Verification", all, a -> a.getSubmittedAt(), a -> a.getDocsVerifiedAt()),
                stage("Credit Scoring", all, a -> a.getDocsVerifiedAt(), a -> a.getScoredAt()),
                stage("Officer Review", all, a -> a.getScoredAt(), a -> a.getDecidedAt()),
                stage("Disbursement", all, a -> a.getOfferRespondedAt(), a -> a.getDisbursedAt())
        );
    }

    private interface InstantExtractor {
        Instant extract(LoanApplication app);
    }

    private TurnaroundStage stage(String name, List<LoanApplication> all, InstantExtractor start, InstantExtractor end) {
        List<Double> days = new ArrayList<>();
        for (LoanApplication app : all) {
            Instant s = start.extract(app);
            Instant e = end.extract(app);
            if (s != null && e != null) {
                days.add(Duration.between(s, e).toMinutes() / (60.0 * 24.0));
            }
        }
        double avg = days.isEmpty() ? 0.0 : days.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        return new TurnaroundStage(name, Math.round(avg * 100) / 100.0);
    }
}
