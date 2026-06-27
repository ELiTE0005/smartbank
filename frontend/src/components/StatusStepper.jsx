const STEPS = ['Submitted', 'Docs', 'Scoring', 'Decision', 'Disbursed']

function stepIndex(status) {
  switch (status) {
    case 'SUBMITTED':
    case 'DOCS_PENDING':
      return 0
    case 'DOCS_VERIFIED':
      return 1
    case 'SCORED':
    case 'OFFICER_REVIEW':
      return 2
    case 'APPROVED':
    case 'REJECTED':
    case 'OFFER_DECLINED':
      return 3
    case 'OFFER_ACCEPTED':
    case 'DISBURSED':
      return 4
    default:
      return 0
  }
}

export default function StatusStepper({ status }) {
  const active = stepIndex(status)
  const failed = status === 'REJECTED' || status === 'OFFER_DECLINED'
  const complete = status === 'DISBURSED'

  return (
    <div className="flex items-center w-full">
      {STEPS.map((label, i) => {
        const done = i < active || (i === active && complete)
        const isCurrent = i === active && !complete
        const isFailedHere = isCurrent && failed
        return (
          <div key={label} className="flex items-center flex-1 last:flex-none">
            <div className="flex flex-col items-center gap-1">
              <div
                className={`w-7 h-7 rounded-full flex items-center justify-center text-xs font-semibold border-2
                  ${isFailedHere ? 'bg-rose-500/20 border-rose-400 text-rose-300' :
                    done ? 'bg-emerald-500/20 border-emerald-400 text-emerald-300' :
                    isCurrent ? 'bg-sky-500/20 border-sky-400 text-sky-300' :
                    'bg-white/5 border-white/15 text-white/40'}`}
              >
                {isFailedHere ? '!' : done ? '✓' : i + 1}
              </div>
              <span className={`text-[11px] ${done || isCurrent ? 'text-white/80' : 'text-white/40'}`}>{label}</span>
            </div>
            {i < STEPS.length - 1 && (
              <div className={`flex-1 h-0.5 mx-1 ${i < active ? 'bg-emerald-400/50' : 'bg-white/10'}`} />
            )}
          </div>
        )
      })}
    </div>
  )
}
