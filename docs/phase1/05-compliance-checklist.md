# Compliance Checklist — Automated Loan Approval Workflow

Scope: regulatory and risk controls the system must satisfy before
go-live. Organized by theme; each item lists what the system must do and
where it's implemented in this design. Adjust named regulations to your
actual jurisdiction (this checklist uses India's RBI framework as the
working example, since "SmartBank" implies a regulated retail lender) —
the underlying control intent (KYC, fair lending, explainability, audit,
data protection) generalizes to most banking regulators.

## 1. KYC / AML

- [ ] Identity verification (ID proof + liveness/photo match) completed before any credit decision is made.
- [ ] PEP (Politically Exposed Person) and sanctions-list screening run automatically on every applicant — implemented as a hard-stop in [01-credit-scoring-criteria.md §4](01-credit-scoring-criteria.md).
- [ ] Source-of-income documentation collected and retained per [02-document-verification-rules.md](02-document-verification-rules.md).
- [ ] Re-screening triggered if applicant details change post-disbursement (name, address, ID).

## 2. Fair Lending / Non-Discrimination

- [ ] Scoring model uses only the documented factors (credit history, DTI, income stability, banking relationship/collateral) — no proxies for protected characteristics (gender, religion, caste, age beyond legal majority, marital status, etc.).
- [ ] Score thresholds and formulas applied identically across all applicants of a given product; no manual override changes weights, only the final decision band action.
- [ ] Periodic disparate-impact analysis: compare approval rates across demographic segments to confirm the model isn't producing discriminatory outcomes, even unintentionally.

## 3. Explainability / Right to Reason

- [ ] Every auto-reject or auto-approve decision generates a human-readable reason (e.g., "DTI 58% exceeds 55% threshold") — not just a numeric score.
- [ ] Customer-facing rejection notice includes actionable reason codes (per [02-document-verification-rules.md §4](02-document-verification-rules.md) and credit decision reasons).
- [ ] Officer overrides of an automated decision require a free-text justification, stored with the decision record.

## 4. Audit Trail / Record-Keeping

- [ ] Every scoring run persists: raw inputs, per-factor points, total score, rules version, timestamp (see [01-credit-scoring-criteria.md §5](01-credit-scoring-criteria.md)).
- [ ] Every document verification action (auto or manual) logs: document hash, validation checks run, pass/fail per check, reviewer ID if manual.
- [ ] Logs are immutable / append-only (no destructive edits) and retained for the regulatory minimum (commonly 7–10 years for loan records — confirm with local regulator).
- [ ] Access to applicant PII and decision records is role-based and itself logged (who viewed what, when).

## 5. Data Privacy

- [ ] Explicit consent captured at application start for: data collection, credit bureau pull, and (if applicable) AI/ML-assisted processing — matches the existing portal consent line ("By using this form you agree with the storage and handling of your data...").
- [ ] PII encrypted at rest and in transit; documents stored with access scoped to authorized roles only.
- [ ] Data retention/deletion policy defined for rejected applications (e.g., purge after N years unless legally required to retain).
- [ ] No applicant data sent to third-party services (e.g., OCR, AI scoring assist) without a data processing agreement and PII minimization (strip/redact before sending where possible).

## 6. Credit Bureau Reporting

- [ ] Loan status (approved, active, delinquent, closed) reported to credit bureau(s) on the regulator-mandated cadence.
- [ ] Dispute-handling process exists for applicants who flag inaccurate bureau data feeding the score.

## 7. Disclosure Requirements

- [ ] Loan offer screen ([04-wireframes.md §B3](04-wireframes.md)) discloses APR/effective interest rate, all fees, prepayment terms, and total repayment amount — not just the headline rate.
- [ ] Amortization schedule available to customer before offer acceptance.
- [ ] Digital lending disclosures (if applicable, e.g., RBI Digital Lending Guidelines): lender identity, grievance officer contact, and key fact statement shown before disbursement.

## 8. Grievance Redressal

- [ ] Customer inquiry channel ([04-wireframes.md §B4](04-wireframes.md)) routes to a designated grievance officer with a defined SLA (e.g., 7 business days).
- [ ] Escalation path to ombudsman/regulator contact published if internal grievance isn't resolved within SLA.

## 9. Operational Risk / SLA Compliance

- [ ] Turnaround-time tracking ([04-wireframes.md §A3](04-wireframes.md)) flags any application exceeding regulator-mandated maximum decision time.
- [ ] System uptime/DR plan in place so document upload and status-tracking aren't blocked for extended periods (regulatory expectation for digital channels).

## 10. Periodic Model Governance

- [ ] Scoring model (weights, thresholds) reviewed at a fixed cadence (e.g., annually) and any change is versioned (`rules_version`), not silently overwritten.
- [ ] Back-testing: sample of auto-approved/auto-rejected decisions periodically reviewed by a human to confirm the model still performs as intended.
