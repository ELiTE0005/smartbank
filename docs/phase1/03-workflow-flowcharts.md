# Workflow Flowcharts

Rendered with Mermaid (GitHub/most Markdown viewers render these inline;
paste into [mermaid.live](https://mermaid.live) or Figma's Mermaid plugin to
export as an image for the Phase 1 design pack).

## 1. End-to-End Loan Approval Workflow

```mermaid
flowchart TD
    A[Customer submits application] --> B[Document Upload]
    B --> C{All required docs uploaded?}
    C -- No --> N1[Notify customer: missing docs]
    N1 --> B
    C -- Yes --> D[Automated Document Verification]
    D --> E{All docs valid?}
    E -- No, hard fail --> N2[Notify customer: rejected doc, request re-upload]
    N2 --> B
    E -- Borderline --> F[Manual Document Review by Officer]
    F --> G{Officer approves docs?}
    G -- No --> N2
    G -- Yes --> H[Credit Scoring Engine]
    E -- Yes --> H
    H --> I{Score Band}
    I -- "80-100 Auto-Approve" --> J[Generate Offer Letter]
    I -- "60-79 Conditional" --> K[Officer Review: adjust terms]
    I -- "40-59 Manual Review" --> L[Senior Officer Review + extra docs]
    I -- "<40 or Hard Stop" --> M[Auto-Reject + reason codes]
    K --> K1{Officer decision}
    K1 -- Approve w/ adjusted terms --> J
    K1 -- Reject --> M
    L --> L1{Senior officer decision}
    L1 -- Approve --> J
    L1 -- Reject --> M
    J --> O[Customer reviews & accepts/rejects offer]
    O -- Accept --> P[Disbursement Workflow]
    O -- Reject/Negotiate --> M2[Application closed - declined by customer]
    M --> Q[Notify customer with reasons + reapply date]
    P --> R[Track disbursement milestones on Employee Dashboard]
    R --> S[Funds disbursed]
    S --> T[Customer notified - loan active]
```

## 2. Credit Scoring Sub-Workflow

```mermaid
flowchart TD
    A[Application enters scoring engine] --> B[Pull Credit Bureau Score]
    A --> C[Compute DTI from declared + verified income]
    A --> D[Compute Income Stability: employment type + tenure]
    A --> E[Compute Banking Relationship / Collateral score]
    B --> F{Hard stop? fraud flag / watchlist / DTI > 65%}
    F -- Yes --> G[Auto-Reject - hard stop reason]
    F -- No --> H[Sum weighted points: Credit 35 + DTI 25 + Income 25 + Relationship 15]
    C --> H
    D --> H
    E --> H
    H --> I{Total Score}
    I -- "80-100" --> J[Auto-Approve]
    I -- "60-79" --> K[Conditional Approve - officer review]
    I -- "40-59" --> L[Manual Review - senior officer]
    I -- "<40" --> M[Auto-Reject]
    J --> N[Persist score breakdown + rules version to audit log]
    K --> N
    L --> N
    M --> N
    G --> N
```

## 3. Document Verification Sub-Workflow

```mermaid
flowchart TD
    A[Document uploaded] --> B[Virus scan + file type/size check]
    B --> C{Passes basic check?}
    C -- No --> D[Auto-reject: invalid file]
    C -- Yes --> E[OCR extraction]
    E --> F[Check: expiry date valid?]
    F -- No --> D
    F -- Yes --> G[Check: name match vs applicant]
    G -- "<70% match" --> D
    G -- "70-90% match" --> H[Route to manual reviewer]
    G -- ">90% match" --> I[Check: document type matches checklist slot]
    I -- No --> D
    I -- Yes --> J[Check: address recency if applicable]
    J -- Fail --> D
    J -- Pass --> K[Duplicate hash check]
    K -- Duplicate found --> H
    K -- Unique --> L[Mark Verified]
    H --> M{Officer decision}
    M -- Approve --> L
    M -- Reject --> D
    D --> N[Notify customer in real time with reason]
    L --> O[Update checklist status + notify customer]
```
