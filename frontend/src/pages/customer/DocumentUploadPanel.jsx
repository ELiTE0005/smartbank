import { useState } from 'react'
import client, { apiErrorMessage } from '../../api/client'
import Badge from '../../components/Badge'
import { DOCUMENT_LABELS, needsExpiry, needsIssueDate } from '../../components/documentLabels'

function latestByType(documents, type) {
  return documents.find((d) => d.type === type)
}

export default function DocumentUploadPanel({ applicationId, requiredTypes, documents, applicantName, onUploaded, readOnly }) {
  const [openType, setOpenType] = useState(null)

  return (
    <div className="space-y-2">
      {requiredTypes.map((type) => {
        const doc = latestByType(documents, type)
        return (
          <div key={type} className="border border-white/10 rounded-lg p-3">
            <div className="flex items-center justify-between gap-3">
              <div>
                <div className="text-sm text-white/90">{DOCUMENT_LABELS[type] || type}</div>
                {doc?.rejectionReason && (
                  <div className="text-xs text-rose-300 mt-0.5">{doc.rejectionReason}</div>
                )}
              </div>
              <div className="flex items-center gap-2 shrink-0">
                {doc ? <Badge value={doc.status} /> : <Badge value="PENDING" />}
                {!readOnly && (!doc || doc.status === 'REJECTED') && (
                  <button onClick={() => setOpenType(openType === type ? null : type)}
                    className="text-xs rounded-md bg-sky-500/20 border border-sky-400/40 text-sky-300 px-2 py-1 hover:bg-sky-500/30">
                    {doc ? 'Re-upload' : 'Upload'}
                  </button>
                )}
              </div>
            </div>
            {openType === type && (
              <UploadForm
                applicationId={applicationId}
                type={type}
                defaultName={applicantName}
                onDone={() => { setOpenType(null); onUploaded() }}
              />
            )}
          </div>
        )
      })}
    </div>
  )
}

function UploadForm({ applicationId, type, defaultName, onDone }) {
  const [file, setFile] = useState(null)
  const [nameOnDocument, setNameOnDocument] = useState(defaultName || '')
  const [expiryDate, setExpiryDate] = useState('')
  const [issueDate, setIssueDate] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    if (!file) {
      setError('Choose a file')
      return
    }
    setError('')
    setLoading(true)
    try {
      const fd = new FormData()
      fd.append('file', file)
      fd.append('type', type)
      fd.append('nameOnDocument', nameOnDocument)
      if (expiryDate) fd.append('expiryDate', expiryDate)
      if (issueDate) fd.append('issueDate', issueDate)
      await client.post(`/applications/${applicationId}/documents`, fd, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      onDone()
    } catch (err) {
      setError(apiErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={submit} className="mt-3 pt-3 border-t border-white/10 grid grid-cols-1 md:grid-cols-2 gap-2 text-xs">
      {error && <div className="md:col-span-2 text-rose-300 bg-rose-500/10 border border-rose-500/30 rounded px-2 py-1">{error}</div>}
      <div className="md:col-span-2">
        <input type="file" accept=".pdf,.jpg,.jpeg,.png" required
          onChange={(e) => setFile(e.target.files[0])}
          className="w-full text-xs text-white/70" />
      </div>
      <div>
        <label className="block text-white/50 mb-1">Name on document</label>
        <input required value={nameOnDocument} onChange={(e) => setNameOnDocument(e.target.value)}
          className="w-full rounded bg-black/30 border border-white/15 px-2 py-1.5 text-white" />
      </div>
      {needsExpiry(type) && (
        <div>
          <label className="block text-white/50 mb-1">Expiry date</label>
          <input type="date" value={expiryDate} onChange={(e) => setExpiryDate(e.target.value)}
            className="w-full rounded bg-black/30 border border-white/15 px-2 py-1.5 text-white" />
        </div>
      )}
      {needsIssueDate(type) && (
        <div>
          <label className="block text-white/50 mb-1">Issue date</label>
          <input type="date" required value={issueDate} onChange={(e) => setIssueDate(e.target.value)}
            className="w-full rounded bg-black/30 border border-white/15 px-2 py-1.5 text-white" />
        </div>
      )}
      <div className="md:col-span-2">
        <button type="submit" disabled={loading}
          className="rounded-md bg-emerald-500/20 border border-emerald-400/40 text-emerald-300 px-3 py-1.5 hover:bg-emerald-500/30 disabled:opacity-50">
          {loading ? 'Uploading...' : 'Submit document'}
        </button>
      </div>
    </form>
  )
}
