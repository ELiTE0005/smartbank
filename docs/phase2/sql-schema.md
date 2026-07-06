# SmartBank — Database Schema (PostgreSQL)

Tables are auto-created by Hibernate (`ddl-auto=update`) on first startup.
All string enums are stored as `VARCHAR` via `@Enumerated(EnumType.STRING)`.

---

## `app_user`

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGSERIAL | PK |
| `full_name` | VARCHAR(255) | NOT NULL |
| `email` | VARCHAR(255) | NOT NULL, UNIQUE |
| `password_hash` | VARCHAR(255) | NOT NULL |
| `role` | VARCHAR(50) | NOT NULL — `CUSTOMER` \| `OFFICER` |
| `created_at` | TIMESTAMP | NOT NULL, default now() |

---

## `loan_application`

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGSERIAL | PK |
| `applicant_id` | BIGINT | NOT NULL, FK → `app_user.id` |
| `status` | VARCHAR(50) | NOT NULL — see ApplicationStatus enum |
| `requested_amount` | NUMERIC | NOT NULL |
| `requested_tenure_months` | INT | NOT NULL |
| `employment_type` | VARCHAR(50) | NOT NULL — `SALARIED_GOVT` \| `SALARIED_PRIVATE` \| `SELF_EMPLOYED_AUDITED` \| `SELF_EMPLOYED_UNVERIFIABLE` \| `CONTRACT` |
| `tenure_months` | INT | NOT NULL (employment tenure) |
| `gross_monthly_income` | NUMERIC | NOT NULL |
| `existing_monthly_emi` | NUMERIC | NOT NULL |
| `bureau_score` | INT | NOT NULL (300–900) |
| `has_recent_default` | BOOLEAN | NOT NULL |
| `watchlist_flag` | BOOLEAN | NOT NULL |
| `fraud_flag` | BOOLEAN | NOT NULL |
| `existing_customer` | BOOLEAN | NOT NULL |
| `relationship_years` | INT | NOT NULL |
| `missed_payment_history` | BOOLEAN | NOT NULL |
| `secured` | BOOLEAN | NOT NULL |
| `ltv_percent` | INT | nullable |
| `credit_history_points` | INT | nullable (set after scoring) |
| `dti_points` | INT | nullable |
| `income_stability_points` | INT | nullable |
| `relationship_points` | INT | nullable |
| `total_score` | INT | nullable |
| `dti_percent` | DOUBLE PRECISION | nullable |
| `decision_band` | VARCHAR(50) | nullable — `AUTO_APPROVE` \| `CONDITIONAL_APPROVE` \| `MANUAL_REVIEW` \| `AUTO_REJECT` |
| `decision_reason` | VARCHAR(1000) | nullable |
| `rules_version` | VARCHAR(50) | nullable |
| `offer_amount` | NUMERIC | nullable |
| `offer_rate_annual_percent` | DOUBLE PRECISION | nullable |
| `offer_tenure_months` | INT | nullable |
| `offer_status` | VARCHAR(50) | NOT NULL — `NOT_AVAILABLE` \| `PENDING_CUSTOMER` \| `ACCEPTED` \| `DECLINED` |
| `officer_notes` | VARCHAR(2000) | nullable |
| `decided_by` | BIGINT | nullable, FK → `app_user.id` |
| `escalated` | BOOLEAN | NOT NULL, default false |
| `escalated_at` | TIMESTAMP | nullable |
| `submitted_at` | TIMESTAMP | NOT NULL |
| `docs_verified_at` | TIMESTAMP | nullable |
| `scored_at` | TIMESTAMP | nullable |
| `decided_at` | TIMESTAMP | nullable |
| `offer_responded_at` | TIMESTAMP | nullable |
| `disbursed_at` | TIMESTAMP | nullable |

### ApplicationStatus values
`SUBMITTED` · `DOCS_PENDING` · `DOCS_VERIFIED` · `SCORED` · `OFFICER_REVIEW` · `APPROVED` · `REJECTED` · `OFFER_ACCEPTED` · `OFFER_DECLINED` · `DISBURSED`

---

## `document_record`

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGSERIAL | PK |
| `application_id` | BIGINT | NOT NULL, FK → `loan_application.id` |
| `type` | VARCHAR(50) | NOT NULL — see DocumentType enum |
| `original_file_name` | VARCHAR(255) | NOT NULL |
| `stored_path` | VARCHAR(255) | NOT NULL |
| `content_type` | VARCHAR(100) | NOT NULL |
| `file_size` | BIGINT | NOT NULL |
| `file_hash` | VARCHAR(64) | NOT NULL (SHA-256 hex) |
| `name_on_document` | VARCHAR(255) | nullable |
| `expiry_date` | DATE | nullable |
| `issue_date` | DATE | nullable |
| `status` | VARCHAR(50) | NOT NULL — `PENDING` \| `VERIFIED` \| `REJECTED` \| `MANUAL_REVIEW` |
| `rejection_reason` | VARCHAR(500) | nullable |
| `uploaded_at` | TIMESTAMP | NOT NULL |
| `reviewed_at` | TIMESTAMP | nullable |
| `reviewed_by` | BIGINT | nullable, FK → `app_user.id` |

### DocumentType values
`ID_PROOF` · `ADDRESS_PROOF` · `PAN_TAX_ID` · `BANK_STATEMENT` · `PAYSLIPS` · `EMPLOYMENT_LETTER` · `AUDITED_FINANCIALS` · `BUSINESS_REGISTRATION` · `COLLATERAL_DOCS`

---

## `audit_log`

Immutable append-only event log. Records every state transition, scoring result, and manual action.

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGSERIAL | PK |
| `application_id` | BIGINT | nullable, FK → `loan_application.id` |
| `action` | VARCHAR(255) | NOT NULL — e.g. `SUBMITTED`, `DOCS_VERIFIED`, `AUTO_APPROVED`, `OFFICER_REJECTED`, `ESCALATED`, `DISBURSED` |
| `detail` | VARCHAR(2000) | NOT NULL |
| `actor` | VARCHAR(255) | NOT NULL — `SYSTEM` or user email |
| `timestamp` | TIMESTAMP | NOT NULL |

---

## `inquiry`

Customer questions sent to the officer team, with responses.

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGSERIAL | PK |
| `application_id` | BIGINT | NOT NULL, FK → `loan_application.id` |
| `topic` | VARCHAR(255) | NOT NULL |
| `message` | VARCHAR(2000) | NOT NULL |
| `response` | VARCHAR(2000) | nullable |
| `answered` | BOOLEAN | NOT NULL, default false |
| `created_at` | TIMESTAMP | NOT NULL |
| `responded_at` | TIMESTAMP | nullable |
| `responded_by` | BIGINT | nullable, FK → `app_user.id` |

---

## `notification`

In-app notifications delivered to users on key workflow events.

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGSERIAL | PK |
| `recipient_id` | BIGINT | NOT NULL, FK → `app_user.id` |
| `application_id` | BIGINT | nullable, FK → `loan_application.id` |
| `message` | VARCHAR(1000) | NOT NULL |
| `read` | BOOLEAN | NOT NULL, default false |
| `created_at` | TIMESTAMP | NOT NULL |

---

## Key relationships

```
app_user ──< loan_application (applicant_id, decided_by)
loan_application ──< document_record
loan_application ──< audit_log
loan_application ──< inquiry
loan_application ──< notification
app_user ──< notification (recipient_id)
app_user ──< inquiry (responded_by)
app_user ──< document_record (reviewed_by)
```

## Useful queries

```sql
-- All applications currently under officer review
SELECT la.id, u.full_name, la.total_score, la.decision_band, la.escalated
FROM loan_application la JOIN app_user u ON u.id = la.applicant_id
WHERE la.status = 'OFFICER_REVIEW'
ORDER BY la.escalated DESC, la.submitted_at ASC;

-- Approval rate
SELECT
  COUNT(*) FILTER (WHERE status IN ('APPROVED','OFFER_ACCEPTED','DISBURSED')) * 100.0 / COUNT(*) AS approval_rate_pct
FROM loan_application;

-- Average days from submission to decision
SELECT AVG(EXTRACT(EPOCH FROM (decided_at - submitted_at)) / 86400) AS avg_days
FROM loan_application
WHERE decided_at IS NOT NULL;

-- Full audit trail for one application
SELECT action, detail, actor, timestamp
FROM audit_log
WHERE application_id = :id
ORDER BY timestamp ASC;

-- Duplicate document hashes (fraud detection cross-check)
SELECT file_hash, COUNT(*) AS occurrences, ARRAY_AGG(application_id) AS app_ids
FROM document_record
GROUP BY file_hash
HAVING COUNT(*) > 1;
```
