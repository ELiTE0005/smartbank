import { useEffect, useState } from 'react'
import client from '../../api/client'
import Card from '../../components/Card'

export default function AnalyticsPanel() {
  const [stages, setStages] = useState([])
  const [summary, setSummary] = useState(null)

  useEffect(() => {
    client.get('/officer/analytics/turnaround').then((res) => setStages(res.data))
    client.get('/officer/analytics/summary').then((res) => setSummary(res.data))
  }, [])

  const max = Math.max(1, ...stages.map((s) => s.avgDays))

  const statTiles = summary ? [
    { label: 'Total', value: summary.total },
    { label: 'Under Review', value: summary.underReview },
    { label: 'Approved', value: summary.approved },
    { label: 'Rejected', value: summary.rejected },
    { label: 'Disbursed', value: summary.disbursed },
    { label: 'Approval Rate', value: `${summary.approvalRatePct}%` },
    { label: 'Avg Score', value: summary.avgScore || '—' },
    { label: 'Avg Days to Decision', value: summary.avgDaysToDecision ? `${summary.avgDaysToDecision}d` : '—' },
  ] : []

  return (
    <div className="space-y-4">
      {summary && (
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
          {statTiles.map((t) => (
            <Card key={t.label}>
              <div className="text-xs text-white/40 mb-1">{t.label}</div>
              <div className="text-2xl font-semibold text-white">{t.value}</div>
            </Card>
          ))}
        </div>
      )}

      <Card title="Turnaround Time by Stage (avg, days)">
        <div className="space-y-3">
          {stages.map((s) => (
            <div key={s.stage}>
              <div className="flex justify-between text-xs text-white/60 mb-1">
                <span>{s.stage}</span>
                <span>{s.avgDays.toFixed(2)} d</span>
              </div>
              <div className="h-2 bg-white/10 rounded-full overflow-hidden">
                <div className="h-full bg-sky-400 rounded-full" style={{ width: `${(s.avgDays / max) * 100}%` }} />
              </div>
            </div>
          ))}
          {stages.length === 0 && <div className="text-sm text-white/50">No data yet.</div>}
        </div>
      </Card>
    </div>
  )
}
