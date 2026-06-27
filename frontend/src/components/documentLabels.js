export const DOCUMENT_LABELS = {
  ID_PROOF: 'Government Photo ID',
  ADDRESS_PROOF: 'Address Proof (≤ 3 months old)',
  PAN_TAX_ID: 'PAN / Tax ID',
  PAYSLIPS: 'Payslips (last 3 months)',
  BANK_STATEMENT: 'Bank Statement (last 6 months)',
  EMPLOYMENT_LETTER: 'Employment Verification Letter',
  AUDITED_FINANCIALS: 'Audited Financials / ITR (2 years)',
  BUSINESS_REGISTRATION: 'Business Registration Proof',
  COLLATERAL_DOCS: 'Collateral Documents',
}

export function needsExpiry(type) {
  return type === 'ID_PROOF' || type === 'PAN_TAX_ID' || type === 'COLLATERAL_DOCS'
}

export function needsIssueDate(type) {
  return type === 'ADDRESS_PROOF'
}
