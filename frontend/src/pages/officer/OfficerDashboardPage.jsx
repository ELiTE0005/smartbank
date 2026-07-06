import { useCallback, useEffect, useState } from 'react'
import client from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import Card from '../../components/Card'
import Badge from '../../components/Badge'
import OfficerApplicationDetail from './OfficerApplicationDetail'
import AnalyticsPanel from './AnalyticsPanel'
import InquiriesPanel from './InquiriesPanel'

const FILTERS = [
  { key: 'ALL', label: 'All' },
  { key: 'AUTO_APPROVE', label: 'Auto-Approved' },
  { key: 'CONDITIONAL_APPROVE', label: 'Conditional' },
  { key: 'MANUAL_REVIEW', label: 'Manual Review' },
  { key: 'AUTO_REJECT', label: 'Rejected' },
]

export default function OfficerDashboardPage() {
  const { user, logout } = useAuth()
  const [tab, setTab] = useState('queue')
  const [queue, setQueue] = useState([])
  const [filter, setFilter] = useState('ALL')
  const [search, setSearch] = useState('')
  const [selectedId, setSelectedId] = useState(null)

  const loadQueue = useCallback(async (searchTerm) => {
    const params = {}
    if (searchTerm) params.search = searchTerm
    const { data } = await client.get('/officer/queue', { params })
    setQueue(data)
  }, [])

  // Debounce search → server
  useEffect(() => {
    const t = setTimeout(() => loadQueue(search), 350)
    return () => clearTimeout(t)
  }, [search, loadQueue])

  // Polling keeps queue fresh (uses current search)
  useEffect(() => {
    const interval = setInterval(() => loadQueue(search), 8000)
    return () => clearInterval(interval)
  }, [search, loadQueue])

  const filtered = queue.filter((row) => {
    if (filter !== 'ALL' && row.decisionBand !== filter) return false
    return true
  })

  return (
    <div className="min-h-screen">
      <header className="flex items-center justify-between px-6 py-4 border-b border-white/10">
        <h1 className="text-lg font-semibold text-white">SmartBank — Loan Officer Dashboard</h1>
        <div className="flex items-center gap-4">
          <span className="text-sm text-white/70">{user?.fullName}</span>
          <button onClick={logout} className="text-xs text-white/50 hover:text-white">Log out</button>
        </div>
      </header>

      <div className="max-w-6xl mx-auto p-6 space-y-4">
        <div className="flex gap-2">
          {[['queue', 'Queue'], ['analytics', 'Analytics'], ['inquiries', 'Inquiries']].map(([key, label]) => (
            <button key={key} onClick={() => { setTab(key); setSelectedId(null) }}
              className={`text-sm rounded-lg px-4 py-2 border ${tab === key ? 'border-sky-400/50 bg-sky-500/10 text-sky-300' : 'border-white/10 bg-white/5 text-white/60 hover:bg-white/10'}`}>
              {label}
            </button>
          ))}
        </div>

        {tab === 'queue' && !selectedId && (
          <Card>
            <div className="flex flex-wrap gap-2 mb-4">
              {FILTERS.map((f) => (
                <button key={f.key} onClick={() => setFilter(f.key)}
                  className={`text-xs rounded-full px-3 py-1 border ${filter === f.key ? 'border-sky-400/50 bg-sky-500/10 text-sky-300' : 'border-white/10 text-white/50 hover:bg-white/5'}`}>
                  {f.label}
                </button>
              ))}
              <input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search applicant / app ID"
                className="ml-auto text-xs rounded-lg bg-black/30 border border-white/15 px-3 py-1.5 text-white" />
            </div>
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-white/40 text-xs uppercase">
                  <th className="py-2">App ID</th>
                  <th>Applicant</th>
                  <th>Score</th>
                  <th>Status</th>
                  <th>Docs</th>
                  <th>Submitted</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((row) => (
                  <tr key={row.id} onClick={() => setSelectedId(row.id)}
                    className="border-t border-white/5 hover:bg-white/5 cursor-pointer">
                    <td className="py-2 text-white/80">#{row.id}</td>
                    <td className="text-white/80">{row.applicantName}</td>
                    <td className="text-white/60 font-mono">{row.totalScore ?? '-'}</td>
                    <td><Badge value={row.status} /></td>
                    <td className="text-white/60">{row.documentsVerifiedCount}/{row.documentsTotalCount}</td>
                    <td className="text-white/40 text-xs">{new Date(row.submittedAt).toLocaleDateString()}</td>
                  </tr>
                ))}
                {filtered.length === 0 && (
                  <tr><td colSpan={6} className="py-6 text-center text-white/40">No applications match this filter.</td></tr>
                )}
              </tbody>
            </table>
          </Card>
        )}

        {tab === 'queue' && selectedId && (
          <div>
            <button onClick={() => setSelectedId(null)} className="text-sm text-sky-300 hover:underline mb-4">
              ← Back to Queue
            </button>
            <OfficerApplicationDetail applicationId={selectedId} onChanged={loadQueue} />
          </div>
        )}

        {tab === 'analytics' && <AnalyticsPanel />}
        {tab === 'inquiries' && <InquiriesPanel />}
      </div>
    </div>
  )
}
