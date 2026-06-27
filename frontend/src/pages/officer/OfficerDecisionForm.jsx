import { useState } from 'react'
import client, { apiErrorMessage } from '../../api/client'

export default function OfficerDecisionForm({ application, onDecided }) {
  const [notes, setNotes] = useState('')
  const [adjustedAmount, setAdjustedAmount] = useState(application.requestedAmount)
  const [adjustedTenureMonths, setAdjustedTenureMonths] = useState(application.requestedTenureMonths)
  const [adjustedRate, setAdjustedRate] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const decide = async (decision) => {
    setError('')
    setLoading(true)
    try {
      const { data } = await client.post(`/officer/applications/${application.id}/decision`, {
        decision,
        officerNotes: notes || null,
        adjustedAmount: decision === 'APPROVE' ? Number(adjustedAmount) : null,
        adjustedTenureMonths: decision === 'APPROVE' ? Number(adjustedTenureMonths) : null,
        adjustedRateAnnualPercent: decision === 'APPROVE' && adjustedRate ? Number(adjustedRate) : null,
      })
      onDecided(data)
    } catch (err) {
      setError(apiErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="space-y-3">
      {error && <div className="text-sm text-rose-300 bg-rose-500/10 border border-rose-500/30 rounded-lg px-3 py-2">{error}</div>}
      <div className="grid grid-cols-3 gap-2">
        <div>
          <label className="block text-[11px] text-white/50 mb-1">Approved amount</label>
          <input type="number" value={adjustedAmount} onChange={(e) => setAdjustedAmount(e.target.value)}
            className="w-full rounded bg-black/30 border border-white/15 px-2 py-1.5 text-sm text-white" />
        </div>
        <div>
          <label className="block text-[11px] text-white/50 mb-1">Tenure (months)</label>
          <input type="number" value={adjustedTenureMonths} onChange={(e) => setAdjustedTenureMonths(e.target.value)}
            className="w-full rounded bg-black/30 border border-white/15 px-2 py-1.5 text-sm text-white" />
        </div>
        <div>
          <label className="block text-[11px] text-white/50 mb-1">Rate % (optional)</label>
          <input type="number" step="0.1" value={adjustedRate} onChange={(e) => setAdjustedRate(e.target.value)}
            placeholder="auto" className="w-full rounded bg-black/30 border border-white/15 px-2 py-1.5 text-sm text-white" />
        </div>
      </div>
      <div>
        <label className="block text-[11px] text-white/50 mb-1">Officer notes</label>
        <textarea value={notes} onChange={(e) => setNotes(e.target.value)} rows={2}
          className="w-full rounded bg-black/30 border border-white/15 px-2 py-1.5 text-sm text-white" />
      </div>
      <div className="flex gap-2">
        <button disabled={loading} onClick={() => decide('APPROVE')}
          className="flex-1 rounded-lg bg-emerald-500 hover:bg-emerald-400 disabled:opacity-50 text-black font-medium py-2 text-sm">
          Approve
        </button>
        <button disabled={loading} onClick={() => decide('REJECT')}
          className="flex-1 rounded-lg bg-rose-500/80 hover:bg-rose-500 disabled:opacity-50 text-white font-medium py-2 text-sm">
          Reject
        </button>
      </div>
    </div>
  )
}
