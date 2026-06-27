const COLORS = {
  // application status
  SUBMITTED: 'bg-slate-600/30 text-slate-300 border-slate-500/40',
  DOCS_PENDING: 'bg-amber-600/20 text-amber-300 border-amber-500/40',
  DOCS_VERIFIED: 'bg-sky-600/20 text-sky-300 border-sky-500/40',
  SCORED: 'bg-sky-600/20 text-sky-300 border-sky-500/40',
  OFFICER_REVIEW: 'bg-amber-600/20 text-amber-300 border-amber-500/40',
  APPROVED: 'bg-emerald-600/20 text-emerald-300 border-emerald-500/40',
  REJECTED: 'bg-rose-600/20 text-rose-300 border-rose-500/40',
  OFFER_ACCEPTED: 'bg-emerald-600/20 text-emerald-300 border-emerald-500/40',
  OFFER_DECLINED: 'bg-rose-600/20 text-rose-300 border-rose-500/40',
  DISBURSED: 'bg-violet-600/20 text-violet-300 border-violet-500/40',
  // decision band / document status
  AUTO_APPROVE: 'bg-emerald-600/20 text-emerald-300 border-emerald-500/40',
  CONDITIONAL_APPROVE: 'bg-amber-600/20 text-amber-300 border-amber-500/40',
  MANUAL_REVIEW: 'bg-amber-600/20 text-amber-300 border-amber-500/40',
  AUTO_REJECT: 'bg-rose-600/20 text-rose-300 border-rose-500/40',
  VERIFIED: 'bg-emerald-600/20 text-emerald-300 border-emerald-500/40',
  PENDING: 'bg-slate-600/30 text-slate-300 border-slate-500/40',
  REJECTED_DOC: 'bg-rose-600/20 text-rose-300 border-rose-500/40',
  // offer status
  NOT_AVAILABLE: 'bg-slate-600/30 text-slate-300 border-slate-500/40',
  PENDING_CUSTOMER: 'bg-amber-600/20 text-amber-300 border-amber-500/40',
  ACCEPTED: 'bg-emerald-600/20 text-emerald-300 border-emerald-500/40',
  DECLINED: 'bg-rose-600/20 text-rose-300 border-rose-500/40',
}

export default function Badge({ value }) {
  const cls = COLORS[value] || 'bg-slate-600/30 text-slate-300 border-slate-500/40'
  return (
    <span className={`inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium border ${cls}`}>
      {String(value).replaceAll('_', ' ')}
    </span>
  )
}
