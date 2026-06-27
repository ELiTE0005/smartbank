# Credit Scoring Criteria & Thresholds

## 1. Purpose

Replace manual, subjective creditworthiness review with a deterministic,
auditable point-based model. Every input maps to a documented band; every
band maps to a fixed point value. No step in the calculation requires human
judgment, so the same application always produces the same score.

## 2. Scoring Parameters & Weights

Total score is out of **100 points**, split across four weighted factors:

| Factor                     | Weight | Rationale                                                            |
|-----------------------------|--------|-----------------------------------------------------------------------|
| Credit History              | 35%    | Strongest predictor of repayment behavior                            |
| Debt-to-Income Ratio (DTI)  | 25%    | Measures current repayment capacity                                  |
| Income Stability            | 25%    | Measures likelihood income continues through loan term               |
| Banking Relationship / Collateral | 15% | Secondary risk mitigants (existing customer history, secured loans)  |

## 3. Factor Definitions & Point Bands

### 3.1 Credit History (35 pts) — Credit Bureau Score (300–900 scale)

| Bureau Score | Points |
|---|---|
| 750–900 | 35 |
| 700–749 | 28 |
| 650–699 | 20 |
| 600–649 | 10 |
| Below 600 or No History | 0 |

**Disqualifying override:** Any active default, write-off, or settlement
flag in the last 24 months → Credit History points capped at 0 regardless
of bureau score.

### 3.2 Debt-to-Income Ratio (25 pts)

```
DTI (%) = (Total Existing Monthly EMI Obligations + Proposed New EMI)
          ÷ Gross Monthly Income × 100
```

| DTI | Points |
|---|---|
| ≤ 30% | 25 |
| 30.01–40% | 18 |
| 40.01–50% | 10 |
| 50.01–55% | 4 |
| > 55% | 0 |

### 3.3 Income Stability (25 pts)

Computed as **Employment Type score (15 pts)** + **Tenure score (10 pts)**.

**Employment Type:**

| Employment Type | Points |
|---|---|
| Government / PSU employee | 15 |
| Salaried — private, MNC/listed company | 12 |
| Salaried — private, other | 9 |
| Self-employed with audited financials ≥ 2 yrs | 8 |
| Self-employed / gig / unverifiable income | 3 |

**Tenure in current job / business:**

| Tenure | Points |
|---|---|
| ≥ 3 years | 10 |
| 1–3 years | 6 |
| 6–12 months | 3 |
| < 6 months | 0 |

Income consistency check (automated, not scored): if the last 3 months'
bank-statement-derived income varies by more than ±30% month-to-month, flag
the application for **manual income verification** before scoring is
finalized.

### 3.4 Banking Relationship / Collateral (15 pts)

| Condition | Points |
|---|---|
| Existing customer ≥ 2 yrs, no missed payments on any product | 8 |
| Existing customer < 2 yrs, no missed payments | 4 |
| New customer | 0 |
| Loan is secured (collateral / LTV ≤ 70%) | +7 |
| Loan is secured (LTV 70–85%) | +4 |
| Unsecured | +0 |

(Sub-max 15; if sum exceeds 15, cap at 15.)

## 4. Eligibility Thresholds

| Total Score | Decision | Action |
|---|---|---|
| 80–100 | **Auto-Approve** | Generate offer letter automatically; no officer review required |
| 60–79 | **Conditional Approve** | Route to loan officer for document/income re-check; can approve with adjusted terms (lower amount, higher rate, shorter tenure) |
| 40–59 | **Manual Review** | Mandatory senior loan officer review; additional documents (e.g., co-applicant, guarantor) may be requested |
| Below 40 | **Auto-Reject** | Auto-generate rejection notice with reason codes; customer may reapply after 90 days |

**Hard stops (auto-reject regardless of score):**
- Active fraud flag on PAN/Aadhaar/SSN-equivalent ID.
- Applicant on regulatory watchlist (PEP/sanctions screening).
- DTI > 65% even after proposed loan.

## 5. Output of the Scoring Engine

For every application the engine must persist:
- Raw inputs used (bureau score, DTI inputs, employment type, tenure, relationship/collateral flags).
- Per-factor points and total score.
- Decision band and resulting action.
- Timestamp and "rules version" used (so re-scoring after a rule change is traceable).

This record is the audit trail referenced in
[05-compliance-checklist.md](05-compliance-checklist.md).
