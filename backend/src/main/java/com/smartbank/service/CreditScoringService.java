package com.smartbank.service;

import com.smartbank.domain.DecisionBand;
import com.smartbank.domain.LoanApplication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements the scoring model documented in docs/phase1/01-credit-scoring-criteria.md.
 * Pure, deterministic math - same inputs always produce the same score and decision band.
 */
@Service
public class CreditScoringService {

    /** Reference annual rate used only to estimate the proposed EMI for the DTI calculation. */
    private static final double REFERENCE_ANNUAL_RATE_PERCENT = 13.0;

    @Value("${smartbank.rules.version}")
    private String rulesVersion;

    public void score(LoanApplication app) {
        List<String> reasons = new ArrayList<>();

        int creditHistoryPoints = scoreCreditHistory(app.getBureauScore(), app.getHasRecentDefault(), reasons);
        double dtiPercent = computeDti(app);
        int dtiPoints = scoreDti(dtiPercent, reasons);
        int incomeStabilityPoints = scoreIncomeStability(app, reasons);
        int relationshipPoints = scoreRelationship(app, reasons);

        int totalScore = creditHistoryPoints + dtiPoints + incomeStabilityPoints + relationshipPoints;

        boolean hardStop = false;
        List<String> hardStopReasons = new ArrayList<>();
        if (Boolean.TRUE.equals(app.getFraudFlag())) {
            hardStop = true;
            hardStopReasons.add("Active fraud flag on identity document");
        }
        if (Boolean.TRUE.equals(app.getWatchlistFlag())) {
            hardStop = true;
            hardStopReasons.add("Applicant on regulatory watchlist (PEP/sanctions)");
        }
        if (dtiPercent > 65.0) {
            hardStop = true;
            hardStopReasons.add(String.format("DTI %.1f%% exceeds hard-stop ceiling of 65%%", dtiPercent));
        }

        DecisionBand band;
        if (hardStop) {
            band = DecisionBand.AUTO_REJECT;
        } else if (totalScore >= 80) {
            band = DecisionBand.AUTO_APPROVE;
        } else if (totalScore >= 60) {
            band = DecisionBand.CONDITIONAL_APPROVE;
        } else if (totalScore >= 40) {
            band = DecisionBand.MANUAL_REVIEW;
        } else {
            band = DecisionBand.AUTO_REJECT;
        }

        List<String> allReasons = new ArrayList<>(hardStopReasons);
        allReasons.addAll(reasons);

        app.setCreditHistoryPoints(creditHistoryPoints);
        app.setDtiPercent(round1(dtiPercent));
        app.setDtiPoints(dtiPoints);
        app.setIncomeStabilityPoints(incomeStabilityPoints);
        app.setRelationshipPoints(relationshipPoints);
        app.setTotalScore(totalScore);
        app.setDecisionBand(band);
        app.setDecisionReason(String.join("; ", allReasons));
        app.setRulesVersion(rulesVersion);
    }

    private double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }

    private int scoreCreditHistory(int bureauScore, boolean hasRecentDefault, List<String> reasons) {
        if (hasRecentDefault) {
            reasons.add("Credit History capped at 0: active default/write-off/settlement in last 24 months");
            return 0;
        }
        int points;
        if (bureauScore >= 750) {
            points = 35;
        } else if (bureauScore >= 700) {
            points = 28;
        } else if (bureauScore >= 650) {
            points = 20;
        } else if (bureauScore >= 600) {
            points = 10;
        } else {
            points = 0;
        }
        reasons.add("Credit History: bureau score " + bureauScore + " -> " + points + "/35");
        return points;
    }

    private double computeDti(LoanApplication app) {
        BigDecimal proposedEmi = estimateMonthlyEmi(
                app.getRequestedAmount(), REFERENCE_ANNUAL_RATE_PERCENT, app.getRequestedTenureMonths());
        BigDecimal totalObligations = app.getExistingMonthlyEmi().add(proposedEmi);
        if (app.getGrossMonthlyIncome().compareTo(BigDecimal.ZERO) <= 0) {
            return 100.0;
        }
        return totalObligations
                .divide(app.getGrossMonthlyIncome(), MathContext.DECIMAL64)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }

    /** Standard reducing-balance EMI formula. */
    public BigDecimal estimateMonthlyEmi(BigDecimal principal, double annualRatePercent, int tenureMonths) {
        double monthlyRate = annualRatePercent / 12.0 / 100.0;
        double p = principal.doubleValue();
        double factor = Math.pow(1 + monthlyRate, tenureMonths);
        double emi = (p * monthlyRate * factor) / (factor - 1);
        return BigDecimal.valueOf(emi).setScale(2, RoundingMode.HALF_UP);
    }

    private int scoreDti(double dtiPercent, List<String> reasons) {
        int points;
        if (dtiPercent <= 30.0) {
            points = 25;
        } else if (dtiPercent <= 40.0) {
            points = 18;
        } else if (dtiPercent <= 50.0) {
            points = 10;
        } else if (dtiPercent <= 55.0) {
            points = 4;
        } else {
            points = 0;
        }
        reasons.add(String.format("DTI: %.1f%% -> %d/25", dtiPercent, points));
        return points;
    }

    private int scoreIncomeStability(LoanApplication app, List<String> reasons) {
        int employmentPoints = app.getEmploymentType().points();
        int tenureMonths = app.getTenureMonths();
        int tenurePoints;
        if (tenureMonths >= 36) {
            tenurePoints = 10;
        } else if (tenureMonths >= 12) {
            tenurePoints = 6;
        } else if (tenureMonths >= 6) {
            tenurePoints = 3;
        } else {
            tenurePoints = 0;
        }
        int total = employmentPoints + tenurePoints;
        reasons.add("Income Stability: employment " + employmentPoints + "/15 + tenure " + tenurePoints + "/10 = " + total + "/25");
        return total;
    }

    private int scoreRelationship(LoanApplication app, List<String> reasons) {
        int relationshipBase;
        if (!app.getExistingCustomer() || app.getMissedPaymentHistory()) {
            relationshipBase = 0;
        } else if (app.getRelationshipYears() >= 2) {
            relationshipBase = 8;
        } else {
            relationshipBase = 4;
        }

        int collateralBonus = 0;
        if (Boolean.TRUE.equals(app.getSecured()) && app.getLtvPercent() != null) {
            if (app.getLtvPercent() <= 70) {
                collateralBonus = 7;
            } else if (app.getLtvPercent() <= 85) {
                collateralBonus = 4;
            }
        }

        int total = Math.min(15, relationshipBase + collateralBonus);
        reasons.add("Relationship/Collateral: " + relationshipBase + " + " + collateralBonus + " (capped) = " + total + "/15");
        return total;
    }
}
