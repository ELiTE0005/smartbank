package com.smartbank.service;

import com.smartbank.domain.DecisionBand;
import com.smartbank.domain.EmploymentType;
import com.smartbank.domain.LoanApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CreditScoringServiceTest {

    private CreditScoringService service;

    @BeforeEach
    void setUp() {
        service = new CreditScoringService();
        ReflectionTestUtils.setField(service, "rulesVersion", "test-v1");
    }

    private LoanApplication strongApplicant() {
        LoanApplication app = new LoanApplication();
        app.setRequestedAmount(BigDecimal.valueOf(500_000));
        app.setRequestedTenureMonths(36);
        app.setEmploymentType(EmploymentType.GOVERNMENT_PSU);
        app.setTenureMonths(48);
        app.setGrossMonthlyIncome(BigDecimal.valueOf(200_000));
        app.setExistingMonthlyEmi(BigDecimal.ZERO);
        app.setBureauScore(780);
        app.setHasRecentDefault(false);
        app.setWatchlistFlag(false);
        app.setFraudFlag(false);
        app.setExistingCustomer(true);
        app.setRelationshipYears(3);
        app.setMissedPaymentHistory(false);
        app.setSecured(false);
        return app;
    }

    @Test
    void strongApplicantIsAutoApproved() {
        LoanApplication app = strongApplicant();
        service.score(app);

        assertThat(app.getCreditHistoryPoints()).isEqualTo(35);
        assertThat(app.getIncomeStabilityPoints()).isEqualTo(25);
        assertThat(app.getRelationshipPoints()).isEqualTo(8);
        assertThat(app.getTotalScore()).isGreaterThanOrEqualTo(80);
        assertThat(app.getDecisionBand()).isEqualTo(DecisionBand.AUTO_APPROVE);
        assertThat(app.getRulesVersion()).isEqualTo("test-v1");
    }

    @Test
    void fraudFlagForcesHardRejectRegardlessOfScore() {
        LoanApplication app = strongApplicant();
        app.setFraudFlag(true);
        service.score(app);

        assertThat(app.getDecisionBand()).isEqualTo(DecisionBand.AUTO_REJECT);
        assertThat(app.getDecisionReason()).contains("fraud flag");
    }

    @Test
    void watchlistFlagForcesHardReject() {
        LoanApplication app = strongApplicant();
        app.setWatchlistFlag(true);
        service.score(app);

        assertThat(app.getDecisionBand()).isEqualTo(DecisionBand.AUTO_REJECT);
        assertThat(app.getDecisionReason()).contains("watchlist");
    }

    @Test
    void excessiveDtiForcesHardReject() {
        LoanApplication app = strongApplicant();
        app.setExistingMonthlyEmi(BigDecimal.valueOf(190_000));
        service.score(app);

        assertThat(app.getDtiPercent()).isGreaterThan(65.0);
        assertThat(app.getDecisionBand()).isEqualTo(DecisionBand.AUTO_REJECT);
        assertThat(app.getDecisionReason()).contains("hard-stop ceiling");
    }

    @Test
    void recentDefaultCapsCreditHistoryAtZero() {
        LoanApplication app = strongApplicant();
        app.setHasRecentDefault(true);
        service.score(app);

        assertThat(app.getCreditHistoryPoints()).isZero();
    }

    @Test
    void weakApplicantIsAutoRejectedOnLowScore() {
        LoanApplication app = new LoanApplication();
        app.setRequestedAmount(BigDecimal.valueOf(100_000));
        app.setRequestedTenureMonths(24);
        app.setEmploymentType(EmploymentType.SELF_EMPLOYED_UNVERIFIABLE);
        app.setTenureMonths(3);
        app.setGrossMonthlyIncome(BigDecimal.valueOf(20_000));
        app.setExistingMonthlyEmi(BigDecimal.valueOf(5_000));
        app.setBureauScore(500);
        app.setHasRecentDefault(false);
        app.setWatchlistFlag(false);
        app.setFraudFlag(false);
        app.setExistingCustomer(false);
        app.setRelationshipYears(0);
        app.setMissedPaymentHistory(false);
        app.setSecured(false);

        service.score(app);

        assertThat(app.getTotalScore()).isLessThan(40);
        assertThat(app.getDecisionBand()).isEqualTo(DecisionBand.AUTO_REJECT);
    }

    @Test
    void securedLoanWithLowLtvAddsCollateralBonus() {
        LoanApplication app = strongApplicant();
        app.setExistingCustomer(false);
        app.setSecured(true);
        app.setLtvPercent(60);
        service.score(app);

        assertThat(app.getRelationshipPoints()).isEqualTo(7);
    }
}
