import { useState } from 'react'
import client, { apiErrorMessage } from '../../api/client'
import Card from '../../components/Card'

const EMPLOYMENT_TYPES = [
  { value: 'GOVERNMENT_PSU', label: 'Government / PSU employee' },
  { value: 'SALARIED_MNC_LISTED', label: 'Salaried - private, MNC/listed company' },
  { value: 'SALARIED_PRIVATE_OTHER', label: 'Salaried - private, other' },
  { value: 'SELF_EMPLOYED_AUDITED', label: 'Self-employed (audited financials, 2+ yrs)' },
  { value: 'SELF_EMPLOYED_UNVERIFIABLE', label: 'Self-employed / gig (unverifiable income)' },
]

const initial = {
  requestedAmount: 500000,
  requestedTenureMonths: 36,
  employmentType: 'SALARIED_PRIVATE_OTHER',
  tenureMonths: 24,
  grossMonthlyIncome: 80000,
  existingMonthlyEmi: 0,
  bureauScore: 720,
  hasRecentDefault: false,
  existingCustomer: false,
  relationshipYears: 0,
  missedPaymentHistory: false,
  secured: false,
  ltvPercent: 70,
}

export default function NewApplicationForm({ onCreated }) {
  const [form, setForm] = useState(initial)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const update = (field, value) => setForm((f) => ({ ...f, [field]: value }))

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const payload = {
        ...form,
        watchlistFlag: false,
        fraudFlag: false,
        ltvPercent: form.secured ? Number(form.ltvPercent) : null,
      }
      const { data } = await client.post('/applications', payload)
      onCreated(data)
    } catch (err) {
      setError(apiErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <Card title="New Loan Application">
      <form onSubmit={submit} className="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
        {error && (
          <div className="md:col-span-2 text-sm text-rose-300 bg-rose-500/10 border border-rose-500/30 rounded-lg px-3 py-2">
            {error}
          </div>
        )}

        <Field label="Loan amount requested">
          <input type="number" min="1" required value={form.requestedAmount}
            onChange={(e) => update('requestedAmount', e.target.value)} className={inputCls} />
        </Field>
        <Field label="Requested tenure (months)">
          <input type="number" min="3" max="360" required value={form.requestedTenureMonths}
            onChange={(e) => update('requestedTenureMonths', e.target.value)} className={inputCls} />
        </Field>

        <Field label="Employment type">
          <select value={form.employmentType} onChange={(e) => update('employmentType', e.target.value)} className={inputCls}>
            {EMPLOYMENT_TYPES.map((t) => <option key={t.value} value={t.value}>{t.label}</option>)}
          </select>
        </Field>
        <Field label="Time in current job / business (months)">
          <input type="number" min="0" required value={form.tenureMonths}
            onChange={(e) => update('tenureMonths', e.target.value)} className={inputCls} />
        </Field>

        <Field label="Gross monthly income">
          <input type="number" min="1" required value={form.grossMonthlyIncome}
            onChange={(e) => update('grossMonthlyIncome', e.target.value)} className={inputCls} />
        </Field>
        <Field label="Existing monthly EMI obligations">
          <input type="number" min="0" required value={form.existingMonthlyEmi}
            onChange={(e) => update('existingMonthlyEmi', e.target.value)} className={inputCls} />
        </Field>

        <Field label="Credit bureau score (300-900)">
          <input type="number" min="300" max="900" required value={form.bureauScore}
            onChange={(e) => update('bureauScore', e.target.value)} className={inputCls} />
        </Field>
        <Checkbox label="Default / write-off / settlement in last 24 months"
          checked={form.hasRecentDefault} onChange={(v) => update('hasRecentDefault', v)} />

        <Checkbox label="I am an existing SmartBank customer"
          checked={form.existingCustomer} onChange={(v) => update('existingCustomer', v)} />
        {form.existingCustomer && (
          <>
            <Field label="Years as a customer">
              <input type="number" min="0" value={form.relationshipYears}
                onChange={(e) => update('relationshipYears', e.target.value)} className={inputCls} />
            </Field>
            <Checkbox label="I have missed payments on an existing product"
              checked={form.missedPaymentHistory} onChange={(v) => update('missedPaymentHistory', v)} />
          </>
        )}

        <Checkbox label="This loan will be secured by collateral"
          checked={form.secured} onChange={(v) => update('secured', v)} />
        {form.secured && (
          <Field label="Loan-to-value (LTV) %">
            <input type="number" min="0" max="100" value={form.ltvPercent}
              onChange={(e) => update('ltvPercent', e.target.value)} className={inputCls} />
          </Field>
        )}

        <div className="md:col-span-2">
          <button type="submit" disabled={loading}
            className="w-full rounded-lg bg-sky-500 hover:bg-sky-400 disabled:opacity-50 text-black font-medium py-2.5 text-sm transition">
            {loading ? 'Submitting...' : 'Submit Application'}
          </button>
        </div>
      </form>
    </Card>
  )
}

const inputCls = 'w-full rounded-lg bg-black/30 border border-white/15 px-3 py-2 text-sm text-white outline-none focus:border-sky-400'

function Field({ label, children }) {
  return (
    <div>
      <label className="block text-xs text-white/60 mb-1">{label}</label>
      {children}
    </div>
  )
}

function Checkbox({ label, checked, onChange }) {
  return (
    <label className="flex items-center gap-2 text-xs text-white/70 md:col-span-2">
      <input type="checkbox" checked={checked} onChange={(e) => onChange(e.target.checked)}
        className="w-4 h-4 accent-sky-500" />
      {label}
    </label>
  )
}
