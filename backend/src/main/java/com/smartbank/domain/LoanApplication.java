package com.smartbank.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "loan_application")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "applicant_id", nullable = false)
    private User applicant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    @Column(nullable = false)
    private BigDecimal requestedAmount;

    @Column(nullable = false)
    private Integer requestedTenureMonths;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmploymentType employmentType;

    @Column(nullable = false)
    private Integer tenureMonths;

    @Column(nullable = false)
    private BigDecimal grossMonthlyIncome;

    @Column(nullable = false)
    private BigDecimal existingMonthlyEmi;

    @Column(nullable = false)
    private Integer bureauScore;

    @Column(nullable = false)
    private Boolean hasRecentDefault = false;

    @Column(nullable = false)
    private Boolean watchlistFlag = false;

    @Column(nullable = false)
    private Boolean fraudFlag = false;

    @Column(nullable = false)
    private Boolean existingCustomer = false;

    @Column(nullable = false)
    private Integer relationshipYears = 0;

    @Column(nullable = false)
    private Boolean missedPaymentHistory = false;

    @Column(nullable = false)
    private Boolean secured = false;

    private Integer ltvPercent;

    private Integer creditHistoryPoints;
    private Integer dtiPoints;
    private Integer incomeStabilityPoints;
    private Integer relationshipPoints;
    private Integer totalScore;
    private Double dtiPercent;

    @Enumerated(EnumType.STRING)
    private DecisionBand decisionBand;

    @Column(length = 1000)
    private String decisionReason;

    private String rulesVersion;

    private BigDecimal offerAmount;
    private Double offerRateAnnualPercent;
    private Integer offerTenureMonths;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OfferStatus offerStatus = OfferStatus.NOT_AVAILABLE;

    @Column(length = 2000)
    private String officerNotes;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "decided_by")
    private User decidedBy;

    @Column(nullable = false)
    private Boolean escalated = false;

    private Instant escalatedAt;

    @Column(nullable = false)
    private Instant submittedAt = Instant.now();

    private Instant docsVerifiedAt;
    private Instant scoredAt;
    private Instant decidedAt;
    private Instant offerRespondedAt;
    private Instant disbursedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getApplicant() {
        return applicant;
    }

    public void setApplicant(User applicant) {
        this.applicant = applicant;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public void setRequestedAmount(BigDecimal requestedAmount) {
        this.requestedAmount = requestedAmount;
    }

    public Integer getRequestedTenureMonths() {
        return requestedTenureMonths;
    }

    public void setRequestedTenureMonths(Integer requestedTenureMonths) {
        this.requestedTenureMonths = requestedTenureMonths;
    }

    public EmploymentType getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(EmploymentType employmentType) {
        this.employmentType = employmentType;
    }

    public Integer getTenureMonths() {
        return tenureMonths;
    }

    public void setTenureMonths(Integer tenureMonths) {
        this.tenureMonths = tenureMonths;
    }

    public BigDecimal getGrossMonthlyIncome() {
        return grossMonthlyIncome;
    }

    public void setGrossMonthlyIncome(BigDecimal grossMonthlyIncome) {
        this.grossMonthlyIncome = grossMonthlyIncome;
    }

    public BigDecimal getExistingMonthlyEmi() {
        return existingMonthlyEmi;
    }

    public void setExistingMonthlyEmi(BigDecimal existingMonthlyEmi) {
        this.existingMonthlyEmi = existingMonthlyEmi;
    }

    public Integer getBureauScore() {
        return bureauScore;
    }

    public void setBureauScore(Integer bureauScore) {
        this.bureauScore = bureauScore;
    }

    public Boolean getHasRecentDefault() {
        return hasRecentDefault;
    }

    public void setHasRecentDefault(Boolean hasRecentDefault) {
        this.hasRecentDefault = hasRecentDefault;
    }

    public Boolean getWatchlistFlag() {
        return watchlistFlag;
    }

    public void setWatchlistFlag(Boolean watchlistFlag) {
        this.watchlistFlag = watchlistFlag;
    }

    public Boolean getFraudFlag() {
        return fraudFlag;
    }

    public void setFraudFlag(Boolean fraudFlag) {
        this.fraudFlag = fraudFlag;
    }

    public Boolean getExistingCustomer() {
        return existingCustomer;
    }

    public void setExistingCustomer(Boolean existingCustomer) {
        this.existingCustomer = existingCustomer;
    }

    public Integer getRelationshipYears() {
        return relationshipYears;
    }

    public void setRelationshipYears(Integer relationshipYears) {
        this.relationshipYears = relationshipYears;
    }

    public Boolean getMissedPaymentHistory() {
        return missedPaymentHistory;
    }

    public void setMissedPaymentHistory(Boolean missedPaymentHistory) {
        this.missedPaymentHistory = missedPaymentHistory;
    }

    public Boolean getSecured() {
        return secured;
    }

    public void setSecured(Boolean secured) {
        this.secured = secured;
    }

    public Integer getLtvPercent() {
        return ltvPercent;
    }

    public void setLtvPercent(Integer ltvPercent) {
        this.ltvPercent = ltvPercent;
    }

    public Integer getCreditHistoryPoints() {
        return creditHistoryPoints;
    }

    public void setCreditHistoryPoints(Integer creditHistoryPoints) {
        this.creditHistoryPoints = creditHistoryPoints;
    }

    public Integer getDtiPoints() {
        return dtiPoints;
    }

    public void setDtiPoints(Integer dtiPoints) {
        this.dtiPoints = dtiPoints;
    }

    public Integer getIncomeStabilityPoints() {
        return incomeStabilityPoints;
    }

    public void setIncomeStabilityPoints(Integer incomeStabilityPoints) {
        this.incomeStabilityPoints = incomeStabilityPoints;
    }

    public Integer getRelationshipPoints() {
        return relationshipPoints;
    }

    public void setRelationshipPoints(Integer relationshipPoints) {
        this.relationshipPoints = relationshipPoints;
    }

    public Integer getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Integer totalScore) {
        this.totalScore = totalScore;
    }

    public Double getDtiPercent() {
        return dtiPercent;
    }

    public void setDtiPercent(Double dtiPercent) {
        this.dtiPercent = dtiPercent;
    }

    public DecisionBand getDecisionBand() {
        return decisionBand;
    }

    public void setDecisionBand(DecisionBand decisionBand) {
        this.decisionBand = decisionBand;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public void setDecisionReason(String decisionReason) {
        this.decisionReason = decisionReason;
    }

    public String getRulesVersion() {
        return rulesVersion;
    }

    public void setRulesVersion(String rulesVersion) {
        this.rulesVersion = rulesVersion;
    }

    public BigDecimal getOfferAmount() {
        return offerAmount;
    }

    public void setOfferAmount(BigDecimal offerAmount) {
        this.offerAmount = offerAmount;
    }

    public Double getOfferRateAnnualPercent() {
        return offerRateAnnualPercent;
    }

    public void setOfferRateAnnualPercent(Double offerRateAnnualPercent) {
        this.offerRateAnnualPercent = offerRateAnnualPercent;
    }

    public Integer getOfferTenureMonths() {
        return offerTenureMonths;
    }

    public void setOfferTenureMonths(Integer offerTenureMonths) {
        this.offerTenureMonths = offerTenureMonths;
    }

    public OfferStatus getOfferStatus() {
        return offerStatus;
    }

    public void setOfferStatus(OfferStatus offerStatus) {
        this.offerStatus = offerStatus;
    }

    public String getOfficerNotes() {
        return officerNotes;
    }

    public void setOfficerNotes(String officerNotes) {
        this.officerNotes = officerNotes;
    }

    public User getDecidedBy() {
        return decidedBy;
    }

    public void setDecidedBy(User decidedBy) {
        this.decidedBy = decidedBy;
    }

    public Boolean getEscalated() {
        return escalated;
    }

    public void setEscalated(Boolean escalated) {
        this.escalated = escalated;
    }

    public Instant getEscalatedAt() {
        return escalatedAt;
    }

    public void setEscalatedAt(Instant escalatedAt) {
        this.escalatedAt = escalatedAt;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Instant getDocsVerifiedAt() {
        return docsVerifiedAt;
    }

    public void setDocsVerifiedAt(Instant docsVerifiedAt) {
        this.docsVerifiedAt = docsVerifiedAt;
    }

    public Instant getScoredAt() {
        return scoredAt;
    }

    public void setScoredAt(Instant scoredAt) {
        this.scoredAt = scoredAt;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }

    public void setDecidedAt(Instant decidedAt) {
        this.decidedAt = decidedAt;
    }

    public Instant getOfferRespondedAt() {
        return offerRespondedAt;
    }

    public void setOfferRespondedAt(Instant offerRespondedAt) {
        this.offerRespondedAt = offerRespondedAt;
    }

    public Instant getDisbursedAt() {
        return disbursedAt;
    }

    public void setDisbursedAt(Instant disbursedAt) {
        this.disbursedAt = disbursedAt;
    }
}
