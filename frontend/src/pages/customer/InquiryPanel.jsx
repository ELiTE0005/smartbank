import { useEffect, useState } from 'react'
import client, { apiErrorMessage } from '../../api/client'
import Card from '../../components/Card'

export default function InquiryPanel({ applicationId }) {
  const [inquiries, setInquiries] = useState([])
  const [topic, setTopic] = useState('Document issue')
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const load = async () => {
    const { data } = await client.get(`/applications/${applicationId}/inquiries`)
    setInquiries(data)
  }

  useEffect(() => { load() }, [applicationId])

  const submit = async (e) => {
    e.preventDefault()
    if (!message.trim()) return
    setError('')
    setLoading(true)
    try {
      await client.post(`/applications/${applicationId}/inquiries`, { topic, message })
      setMessage('')
      await load()
    } catch (err) {
      setError(apiErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <Card title="Have a question?">
      <form onSubmit={submit} className="space-y-2 mb-4">
        {error && <div className="text-sm text-rose-300 bg-rose-500/10 border border-rose-500/30 rounded-lg px-3 py-2">{error}</div>}
        <select value={topic} onChange={(e) => setTopic(e.target.value)}
          className="w-full rounded-lg bg-black/30 border border-white/15 px-3 py-2 text-sm text-white">
          <option>Document issue</option>
          <option>Credit score / decision</option>
          <option>Offer terms</option>
          <option>Disbursement timeline</option>
          <option>Other</option>
        </select>
        <textarea value={message} onChange={(e) => setMessage(e.target.value)} rows={2} required
          placeholder="Type your question..."
          className="w-full rounded-lg bg-black/30 border border-white/15 px-3 py-2 text-sm text-white outline-none focus:border-sky-400" />
        <button type="submit" disabled={loading}
          className="rounded-lg bg-sky-500 hover:bg-sky-400 disabled:opacity-50 text-black font-medium px-4 py-1.5 text-sm">
          {loading ? 'Sending...' : 'Send'}
        </button>
      </form>

      {inquiries.length > 0 && (
        <div className="space-y-2">
          {inquiries.map((i) => (
            <div key={i.id} className="border border-white/10 rounded-lg p-3 text-sm">
              <div className="flex justify-between text-white/80">
                <span className="font-medium">{i.topic}</span>
                <span className="text-xs text-white/40">{i.answered ? 'Answered' : 'Pending'}</span>
              </div>
              <p className="text-white/60 text-xs mt-1">{i.message}</p>
              {i.response && (
                <div className="mt-2 border-t border-white/10 pt-2">
                  <p className="text-emerald-300 text-xs">{i.response}</p>
                  {i.respondedByName && (
                    <p className="text-white/30 text-[10px] mt-1">— {i.respondedByName}</p>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </Card>
  )
}
