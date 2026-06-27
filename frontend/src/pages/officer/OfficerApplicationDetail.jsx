import { useEffect, useState } from 'react'
import client, { apiErrorMessage } from '../../api/client'
import Card from '../../components/Card'
import Badge from '../../components/Badge'
import ScoreBreakdown from '../../components/ScoreBreakdown'
import DocumentUploadPanel from '../customer/DocumentUploadPanel'
import OfficerDecisionForm from './OfficerDecisionForm'

export default function OfficerApplicationDetail({ applicationId, onChanged }) {
  const [application, setApplication] = useState(null)
  const [documents, setDocuments] = useState([])
  const [requiredTypes, setRequiredTypes] = useState([])
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const load = async () => {
    const [appRes, docsRes, typesRes] = await Promise.all([
      client.get(`/officer/applications/${applicationId}`),
      client.get(`/applications/${applicationId}/documents`),
      client.get(`/applications/${applicationId}/documents/required-types`),
    ])
    setApplication(appRes.data)
    setDocuments(docsRes.data)
    setRequiredTypes(typesRes.data)
  }

  useEffect(() => { load() }, [applicationId])

  const disburse = async () => {
    setError('')
    setBusy(true)
    try {
      const { data } = await client.post(`/officer/applications/${applicationId}/disburse`)
      setApplication(data)
      onChanged()
    } catch (err) {
      setError(apiErrorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  if (!application) return <div className="text-white/50 text-sm">Loading...</div>

  return (
    <div className="space-y-4">
      {error && <div className="text-sm text-rose-300 bg-rose-500/10 border border-rose-500/30 rounded-lg px-3 py-2">{error}</div>}

      <Card>
        <div className="flex items-center justify-between mb-1">
          <h3 className="text-white font-semibold">#{application.id} - {application.applicantName}</h3>
          <Badge value={application.status} />
        </div>
        <p className="text-xs text-white/50">{application.applicantEmail}</p>
        <p className="text-sm text-white/70 mt-2">
          Requested ₹{Number(application.requestedAmount).toLocaleString('en-IN')} over {application.requestedTenureMonths} months
        </p>
      </Card>

      <Card title="Credit Score Breakdown">
        <ScoreBreakdown score={application.scoreBreakdown} />
      </Card>

      <Card title="Document Checklist">
        <DocumentUploadPanel
          applicationId={application.id}
          requiredTypes={requiredTypes}
          documents={documents}
          readOnly
        />
      </Card>

      {application.status === 'OFFICER_REVIEW' && (
        <Card title="Officer Decision">
          <OfficerDecisionForm application={application} onDecided={(data) => { setApplication(data); onChanged() }} />
        </Card>
      )}

      {application.status === 'OFFER_ACCEPTED' && (
        <Card title="Disbursement">
          <p className="text-sm text-white/60 mb-3">Customer accepted the offer. Mark funds as disbursed once processed.</p>
          <button onClick={disburse} disabled={busy}
            className="rounded-lg bg-violet-500 hover:bg-violet-400 disabled:opacity-50 text-black font-medium px-4 py-2 text-sm">
            {busy ? 'Processing...' : 'Mark Disbursed'}
          </button>
        </Card>
      )}

      {application.officerNotes && (
        <Card title="Officer Notes">
          <p className="text-sm text-white/70">{application.officerNotes}</p>
        </Card>
      )}
    </div>
  )
}
