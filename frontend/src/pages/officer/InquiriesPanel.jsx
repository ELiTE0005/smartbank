import { useEffect, useState } from 'react'
import client, { apiErrorMessage } from '../../api/client'
import Card from '../../components/Card'

export default function InquiriesPanel() {
  const [inquiries, setInquiries] = useState([])
  const [drafts, setDrafts] = useState({})
  const [error, setError] = useState('')

  const load = () => client.get('/officer/inquiries').then((res) => setInquiries(res.data))

  useEffect(() => { load() }, [])

  const respond = async (id) => {
    const response = drafts[id]
    if (!response?.trim()) return
    setError('')
    try {
      await client.post(`/officer/inquiries/${id}/respond`, { response })
      setDrafts((d) => ({ ...d, [id]: '' }))
      load()
    } catch (err) {
      setError(apiErrorMessage(err))
    }
  }

  return (
    <Card title="Open Customer Inquiries">
      {error && <div className="text-sm text-rose-300 bg-rose-500/10 border border-rose-500/30 rounded-lg px-3 py-2 mb-3">{error}</div>}
      {inquiries.length === 0 && <div className="text-sm text-white/50">No open inquiries.</div>}
      <div className="space-y-3">
        {inquiries.map((i) => (
          <div key={i.id} className="border border-white/10 rounded-lg p-3 text-sm">
            <div className="flex justify-between text-white/80">
              <span className="font-medium">App #{i.applicationId} - {i.topic}</span>
              <span className="text-xs text-white/40">{new Date(i.createdAt).toLocaleString()}</span>
            </div>
            <p className="text-white/60 text-xs mt-1">{i.message}</p>
            <div className="flex gap-2 mt-2">
              <input value={drafts[i.id] || ''} onChange={(e) => setDrafts((d) => ({ ...d, [i.id]: e.target.value }))}
                placeholder="Type a response..."
                className="flex-1 rounded bg-black/30 border border-white/15 px-2 py-1.5 text-xs text-white" />
              <button onClick={() => respond(i.id)}
                className="text-xs rounded-md bg-sky-500/20 border border-sky-400/40 text-sky-300 px-3 py-1.5 hover:bg-sky-500/30">
                Send
              </button>
            </div>
          </div>
        ))}
      </div>
    </Card>
  )
}
