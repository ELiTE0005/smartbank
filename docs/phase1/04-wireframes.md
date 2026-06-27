# Wireframes — Employee Dashboard & Customer Portal

Text/ASCII wireframes for low-fidelity review. These map 1:1 to frames to
build out in Figma for the final Phase 1 design pack — each section below
is one Figma frame.

---

## A. Employee Dashboard

### A1. Loan Queue (landing view)

```
┌─────────────────────────────────────────────────────────────────────────┐
│ SmartBank — Loan Officer Dashboard            🔔 3   👤 R.Sharma  ▾      │
├─────────────────────────────────────────────────────────────────────────┤
│ [ All ] [ Auto-Approved ] [ Conditional ] [ Manual Review ] [ Rejected ] │
│ Search applicant / app ID 🔎       Filter: Branch ▾  Date range ▾       │
├─────────────────────────────────────────────────────────────────────────┤
│ App ID    Applicant       Score   Status            SLA Clock   Docs    │
│ #10234    A. Mehta         84     Auto-Approved      —          ✅ 4/4  │
│ #10235    R. Iyer          67     Conditional Review ⏱ 6h left  ✅ 5/5  │
│ #10236    S. Khan          52     Manual Review      ⏱ 18h left ⚠ 3/5  │
│ #10237    P. Das           31     Auto-Rejected      —          ✅ 4/4  │
├─────────────────────────────────────────────────────────────────────────┤
│ Avg. turnaround this week: 2.3 days   |   Pending my action: 4          │
└─────────────────────────────────────────────────────────────────────────┘
```

### A2. Application Detail (drill-in from queue row)

```
┌─────────────────────────────────────────────────────────────────────────┐
│ ← Back to Queue        Application #10236 — S. Khan                    │
├───────────────────────────────┬───────────────────────────────────────--┤
│ CREDIT SCORE BREAKDOWN         │ DOCUMENT CHECKLIST                     │
│ ───────────────────────────    │ ──────────────────────                  │
│ Credit History     18 / 35     │ ☑ ID Proof          Verified           │
│ DTI                10 / 25     │ ☑ Address Proof     Verified           │
│ Income Stability   12 / 25     │ ☐ Payslips (3 mo)   ⚠ Manual review    │
│ Relationship        4 / 15     │ ☐ Bank Statement    Pending upload     │
│ ─────────────────────────────  │ ☑ PAN / Tax ID       Verified          │
│ TOTAL: 52 / 100  → Manual Review│                                       │
│ Rules version: v1.3            │ [ Request missing docs ]               │
├───────────────────────────────┴───────────────────────────────────────--┤
│ Turnaround Tracker:                                                     │
│  Submitted → Docs (1.2d) → Scoring (0.1d) → [ Review: 0.8d so far ]     │
├──────────────────────────────────────────────────────────────────────---┤
│  Officer Notes: [______________________________________________]       │
│                                                                          │
│  [ Approve ]   [ Approve w/ adjusted terms ]   [ Reject ]   [ Escalate ]│
└─────────────────────────────────────────────────────────────────────────┘
```

### A3. Turnaround / SLA Analytics (dashboard tab)

```
┌─────────────────────────────────────────────────────────────────────────┐
│ Turnaround Time by Stage (avg, last 30 days)                            │
│ Document Upload        ▓▓▓▓▓▓▓▓ 1.4 days                                │
│ Document Verification  ▓▓▓ 0.3 days                                     │
│ Credit Scoring         ▓ 0.05 days (auto)                               │
│ Officer Review         ▓▓▓▓▓▓ 1.1 days                                  │
│ Disbursement           ▓▓▓▓ 0.8 days                                    │
│ ────────────────────────────────────────                                │
│ Bottleneck flag: Officer Review > 24h SLA on 12 active apps  [View →]   │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## B. Customer Portal

### B1. Application Status (landing view)

```
┌─────────────────────────────────────────────────────────────────────────┐
│ SmartBank                                          👤 Arjun  🔔  ⚙      │
├─────────────────────────────────────────────────────────────────────────┤
│ Loan Application #10236                                                 │
│                                                                          │
│  ●──────────●──────────●──────────○──────────○                         │
│  Submitted   Docs       Scoring    Review     Disbursed                 │
│  ✅ Done     ✅ Done    ✅ Done    🔵 In progress                       │
│                                                                          │
│  Current status: Under manual review — expected by Thu, 14:00          │
│                                                                          │
│  ⚠ Action needed: 1 document pending          [ Upload now → ]          │
└─────────────────────────────────────────────────────────────────────────┘
```

### B2. Document Upload

```
┌─────────────────────────────────────────────────────────────────────────┐
│ Required Documents                                                      │
├─────────────────────────────────────────────────────────────────────────┤
│ ID Proof              ✅ Verified                       [View]          │
│ Address Proof         ✅ Verified                       [View]          │
│ PAN / Tax ID           ✅ Verified                       [View]          │
│ Payslips (last 3 mo)   ⚠ Rejected — name mismatch        [Re-upload]    │
│ Bank Statement (6 mo)  ⬆ Not uploaded                    [Upload]       │
├─────────────────────────────────────────────────────────────────────────┤
│  Drop file here or [ Browse ]   PDF/JPG/PNG, max 10MB                   │
└─────────────────────────────────────────────────────────────────────────┘
```

### B3. Loan Offer Acceptance

```
┌─────────────────────────────────────────────────────────────────────────┐
│ Your Loan Offer                                                         │
├─────────────────────────────────────────────────────────────────────────┤
│  Amount Approved:    ₹ 5,00,000                                         │
│  Tenure:             36 months                                         │
│  Interest Rate:      11.5% p.a. (reduced from standard 13% — relationship│
│                       discount applied)                                 │
│  Monthly EMI:        ₹ 16,490                                          │
│  Processing Fee:     ₹ 2,500                                           │
│                                                                          │
│  [ View full terms / amortization schedule ]                           │
│                                                                          │
│  [ Accept Offer ]      [ Request Changes ]      [ Decline ]            │
└─────────────────────────────────────────────────────────────────────────┘
```

### B4. Customer Inquiry / Support

```
┌─────────────────────────────────────────────────────────────────────────┐
│ Have a question about your application?                                 │
├─────────────────────────────────────────────────────────────────────────┤
│ [ Topic: Document issue ▾ ]                                             │
│ [ Message: ________________________________________________ ]          │
│ [ Attach file (optional) ]                                              │
│                                                              [ Send ]    │
├─────────────────────────────────────────────────────────────────────────┤
│ Past inquiries:                                                         │
│  • "Why was my payslip rejected?" — Answered, 2h ago                    │
└─────────────────────────────────────────────────────────────────────────┘
```
