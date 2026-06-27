import { useState } from 'react'
import client, { apiErrorMessage } from '../../api/client'
import Card from '../../components/Card'

function computeEmi(principal, annualRatePercent, tenureMonths) {
  const r = annualRatePercent / 12 / 100
  const factor = Math.pow(1 + r, tenureMonths)
  return (principal * r * factor) / (factor - 1)
}

export default function OfferCard({ application, onResponded }) {
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const { offerAmount, offerRateAnnualPercent, offerTenureMonths, offerStatus } = application
  const emi = computeEmi(offerAmount, offerRateAnnualPercent, offerTenureMonths)

  const respond = async (accept) => {
    setError('')
    setLoading(true)
    try {
      const { data } = await client.post(`/applications/${application.id}/offer/respond`, { accept })
      onResponded(data)
    } catch (err) {
      setError(apiErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <Card title="Your Loan Offer">
      {error && <div className="text-sm text-rose-300 bg-rose-500/10 border border-rose-500/30 rounded-lg px-3 py-2 mb-3">{error}</div>}
      <div className="grid grid-cols-2 gap-3 text-sm mb-4">
        <Stat label="Amount Approved" value={`₹ ${Number(offerAmount).toLocaleString('en-IN')}`} />
        <Stat label="Tenure" value={`${offerTenureMonths} months`} />
        <Stat label="Interest Rate" value={`${offerRateAnnualPercent}% p.a.`} />
        <Stat label="Monthly EMI" value={`₹ ${emi.toLocaleString('en-IN', { maximumFractionDigits: 0 })}`} />
      </div>
      {offerStatus === 'PENDING_CUSTOMER' && (
        <div className="flex gap-2">
          <button onClick={() => respond(true)} disabled={loading}
            className="flex-1 rounded-lg bg-emerald-500 hover:bg-emerald-400 disabled:opacity-50 text-black font-medium py-2 text-sm">
            Accept Offer
          </button>
          <button onClick={() => respond(false)} disabled={loading}
            className="flex-1 rounded-lg bg-white/10 hover:bg-white/15 disabled:opacity-50 text-white font-medium py-2 text-sm">
            Decline
          </button>
        </div>
      )}
      {offerStatus === 'ACCEPTED' && (
        <div className="text-sm text-emerald-300">Offer accepted. Awaiting disbursement.</div>
      )}
      {offerStatus === 'DECLINED' && (
        <div className="text-sm text-rose-300">You declined this offer.</div>
      )}
    </Card>
  )
}

function Stat({ label, value }) {
  return (
    <div>
      <div className="text-[11px] text-white/50">{label}</div>
      <div className="text-white font-medium">{value}</div>
    </div>
  )
}
