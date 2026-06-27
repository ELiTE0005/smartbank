# Document Verification Workflow & Automation Rules

## 1. Required Documents (by applicant type)

| Document | Salaried | Self-Employed | Notes |
|---|---|---|---|
| Government Photo ID (passport/license/national ID) | Required | Required | Name must match application |
| Address Proof (utility bill / lease, ≤ 3 months old) | Required | Required | |
| PAN / Tax ID | Required | Required | |
| Latest 3 months payslips | Required | — | |
| Bank statements (last 6 months) | Required | Required | Used for income consistency check |
| Employment verification letter | Required | — | |
| Audited financials / ITR (last 2 years) | — | Required | |
| Business registration proof | — | Required | |
| Collateral documents (title deed, valuation report) | If secured loan | If secured loan | |

## 2. Upload Workflow (Customer-Facing)

1. Customer logs into the portal and sees a **document checklist** for their
   applicant type, each item tagged `Pending / Uploaded / Verified / Rejected`.
2. Upload accepts PDF/JPG/PNG, max 10 MB per file, virus-scanned on receipt.
3. On upload, the file is immediately queued for automated validation
   (Section 3). Status updates from `Uploaded` → `Verified` or `Rejected`
   without waiting for an officer, unless a rule requires manual escalation.
4. Customer receives a real-time notification (in-app + email) on every
   status change, including the specific reason if rejected.
5. Customer can re-upload a corrected document against the same checklist
   item; history of all versions is retained for audit.

## 3. Automated Validation Rules

| Check | Logic | On Failure |
|---|---|---|
| **Expiry date** | Extract expiry field (OCR/metadata); reject if `expiry_date < today` or `expiry_date < loan_disbursement_estimate + 30 days` | Reject: "Document expired / expires before loan term ends" |
| **Name match** | Normalize and fuzzy-match (Levenshtein ≥ 90% similarity) extracted name vs. applicant's name on file | Reject: "Name on document does not match applicant" → flagged for manual review if similarity 70–90% |
| **Document type match** | Classify uploaded file (OCR/keyword + file type) and confirm it matches the checklist slot it was uploaded against | Reject: "Uploaded file does not match required document type" |
| **Address recency** | For address proof, confirm issue/bill date ≤ 3 months old | Reject: "Address proof older than 3 months" |
| **Legibility / completeness** | OCR confidence score; reject if below threshold or page count doesn't match expected template | Reject: "Document unreadable — please re-upload a clearer scan" |
| **Duplicate detection** | Hash-check against documents already on file for this applicant/another applicant | Flag for manual fraud review if same document used by two different applicant IDs |
| **Income consistency** | Cross-check payslip/ITR income vs. bank statement credits (±20% tolerance) | Flag for manual income verification (does not hard-reject) |

## 4. Notification Rules (Real-Time)

| Trigger | Channel | Message Template |
|---|---|---|
| Document missing at submission | In-app banner + email | "Your application is missing: {document_name}. Upload by {SLA_date} to avoid delay." |
| Document auto-rejected | In-app + push + email | "{document_name} was rejected: {reason}. Please re-upload." |
| Document auto-verified | In-app | "{document_name} verified ✓" |
| All documents verified | In-app + email | "All documents verified. Your application has moved to credit scoring." |
| Document pending > 48 hrs with no upload | Email reminder | "Reminder: {document_name} still required." |

## 5. Escalation to Manual Review

A document is routed to a human reviewer (not auto-rejected/approved) when:
- Name-match similarity falls in the 70–90% band.
- OCR confidence is below threshold but file is not obviously invalid.
- Duplicate-document hash matches another applicant.
- Income consistency check fails by more than the tolerance band.

Manual review decisions (approve/reject) are logged with reviewer ID and
reason, feeding the same audit trail as automated decisions.
