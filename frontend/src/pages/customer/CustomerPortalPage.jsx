import { useCallback, useEffect, useState } from 'react'
import client from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import NotificationBell from '../../components/NotificationBell'
import Card from '../../components/Card'
import Badge from '../../components/Badge'
import StatusStepper from '../../components/StatusStepper'
import ScoreBreakdown from '../../components/ScoreBreakdown'
import NewApplicationForm from './NewApplicationForm'
import DocumentUploadPanel from './DocumentUploadPanel'
import OfferCard from './OfferCard'
import InquiryPanel from './InquiryPanel'

function AuditTrail({ applicationId }) {
  const [log, setLog] = useState([])
  const [open, setOpen] = useState(false)

  useEffect(() => {
    if (open) {
      client.get(`/applications/${applicationId}/audit`).then((r) => setLog(r.data))
    }
  }, [open, applicationId])

  return (
    <Card>
      <button onClick={() => setOpen((v) => !v)}
        className="w-full flex items-center justify-between text-sm text-white/60 hover:text-white">
        <span>Application History</span>
        <span>{open ? '▲' : '▼'}</span>
      </button>
      {open && (
        <div className="mt-3 space-y-2 max-h-56 overflow-y-auto">
          {log.length === 0 && <p className="text-xs text-white/40">No history yet.</p>}
          {log.map((entry) => (
            <div key={entry.id} className="flex gap-3 text-xs border-l-2 border-white/10 pl-3">
              <div className="flex-1">
                <span className="text-sky-300 font-medium">{entry.action.replace(/_/g, ' ')}</span>
                <span className="text-white/50 ml-2">{entry.detail}</span>
              </div>
              <div className="text-white/30 shrink-0">{new Date(entry.timestamp).toLocaleString()}</div>
            </div>
          ))}
        </div>
      )}
    </Card>
  )
}

export default function CustomerPortalPage() {
  const { user, logout } = useAuth()
  const [applications, setApplications] = useState([])
  const [selectedId, setSelectedId] = useState(null)
  const [documents, setDocuments] = useState([])
  const [requiredTypes, setRequiredTypes] = useState([])
  const [showNewForm, setShowNewForm] = useState(false)
  const [loading, setLoading] = useState(true)

  const loadApplications = useCallback(async (preferId) => {
    const { data } = await client.get('/applications')
    setApplications(data)
    if (data.length === 0) {
      setShowNewForm(true)
      setSelectedId(null)
    } else {
      setShowNewForm(false)
      setSelectedId(preferId ?? data[0].id)
    }
    return data
  }, [])

  useEffect(() => {
    loadApplications().finally(() => setLoading(false))
  }, [loadApplications])

  const selected = applications.find((a) => a.id === selectedId)

  const loadDocs = useCallback(async (id) => {
    const [docsRes, typesRes] = await Promise.all([
      client.get(`/applications/${id}/documents`),
      client.get(`/applications/${id}/documents/required-types`),
    ])
    setDocuments(docsRes.data)
    setRequiredTypes(typesRes.data)
  }, [])

  useEffect(() => {
    if (selectedId) loadDocs(selectedId)
  }, [selectedId, loadDocs])

  // Lightweight polling so officer-side actions (decision, disbursement, inquiry replies)
  // show up without the customer needing to refresh.
  useEffect(() => {
    if (!selectedId) return
    const interval = setInterval(() => {
      loadApplications(selectedId)
    }, 6000)
    return () => clearInterval(interval)
  }, [selectedId, loadApplications])

  if (loading) {
    return <div className="min-h-screen flex items-center justify-center text-white/50">Loading...</div>
  }

  return (
    <div className="min-h-screen">
      <header className="flex items-center justify-between px-6 py-4 border-b border-white/10">
        <h1 className="text-lg font-semibold text-white">SmartBank</h1>
        <div className="flex items-center gap-4">
          <NotificationBell />
          <span className="text-sm text-white/70">{user?.fullName}</span>
          <button onClick={logout} className="text-xs text-white/50 hover:text-white">Log out</button>
        </div>
      </header>

      <div className="max-w-6xl mx-auto p-6 grid grid-cols-1 md:grid-cols-[220px_1fr] gap-6">
        <aside className="space-y-2">
          <button onClick={() => setShowNewForm(true)}
            className="w-full text-sm rounded-lg bg-sky-500/20 border border-sky-400/40 text-sky-300 px-3 py-2 hover:bg-sky-500/30">
            + New Application
          </button>
          {applications.map((app) => (
            <button key={app.id} onClick={() => { setSelectedId(app.id); setShowNewForm(false) }}
              className={`w-full text-left rounded-lg border px-3 py-2 text-sm transition ${
                selectedId === app.id && !showNewForm ? 'border-sky-400/50 bg-sky-500/10' : 'border-white/10 bg-white/5 hover:bg-white/10'
              }`}>
              <div className="text-white/90">#{app.id} · ₹{Number(app.requestedAmount).toLocaleString('en-IN')}</div>
              <div className="mt-1"><Badge value={app.status} /></div>
            </button>
          ))}
        </aside>

        <main className="space-y-6">
          {showNewForm && (
            <NewApplicationForm onCreated={(app) => loadApplications(app.id)} />
          )}

          {!showNewForm && selected && (
            <>
              <Card>
                <div className="flex items-center justify-between mb-4">
                  <h2 className="text-white font-semibold">Application #{selected.id}</h2>
                  <Badge value={selected.status} />
                </div>
                <StatusStepper status={selected.status} />
              </Card>

              <Card title="Document Checklist">
                <DocumentUploadPanel
                  applicationId={selected.id}
                  requiredTypes={requiredTypes}
                  documents={documents}
                  applicantName={user?.fullName}
                  onUploaded={() => { loadDocs(selected.id); loadApplications(selected.id) }}
                />
              </Card>

              {selected.scoreBreakdown && (
                <Card title="Credit Score Breakdown">
                  <ScoreBreakdown score={selected.scoreBreakdown} />
                </Card>
              )}

              {selected.offerStatus !== 'NOT_AVAILABLE' && (
                <OfferCard application={selected} onResponded={() => loadApplications(selected.id)} />
              )}

              {selected.status === 'DISBURSED' && (
                <Card title="Loan Active">
                  <p className="text-sm text-emerald-300">
                    Funds disbursed on {new Date(selected.disbursedAt).toLocaleString()}. Your loan is now active.
                  </p>
                </Card>
              )}

              <InquiryPanel applicationId={selected.id} />
              <AuditTrail applicationId={selected.id} />
            </>
          )}
        </main>
      </div>
    </div>
  )
}
