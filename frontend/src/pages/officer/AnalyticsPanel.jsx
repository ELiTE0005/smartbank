import { useEffect, useState } from 'react'
import client from '../../api/client'
import Card from '../../components/Card'

export default function AnalyticsPanel() {
  const [stages, setStages] = useState([])

  useEffect(() => {
    client.get('/officer/analytics/turnaround').then((res) => setStages(res.data))
  }, [])

  const max = Math.max(1, ...stages.map((s) => s.avgDays))

  return (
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
  )
}
