import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { apiErrorMessage } from '../api/client'

export default function SignupPage() {
  const { signup } = useAuth()
  const navigate = useNavigate()
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [role, setRole] = useState('CUSTOMER')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const data = await signup(fullName, email, password, role)
      navigate(data.role === 'OFFICER' ? '/officer' : '/portal')
    } catch (err) {
      setError(apiErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center px-4">
      <form onSubmit={submit} className="w-full max-w-sm rounded-xl border border-white/10 bg-white/5 p-8 space-y-4">
        <h1 className="text-xl font-semibold text-white">Create account</h1>
        <p className="text-sm text-white/50">SmartBank loan portal</p>

        {error && <div className="text-sm text-rose-300 bg-rose-500/10 border border-rose-500/30 rounded-lg px-3 py-2">{error}</div>}

        <div>
          <label className="block text-xs text-white/60 mb-1">Full name</label>
          <input
            required value={fullName} onChange={(e) => setFullName(e.target.value)}
            className="w-full rounded-lg bg-black/30 border border-white/15 px-3 py-2 text-sm text-white outline-none focus:border-sky-400"
          />
        </div>
        <div>
          <label className="block text-xs text-white/60 mb-1">Email</label>
          <input
            type="email" required value={email} onChange={(e) => setEmail(e.target.value)}
            className="w-full rounded-lg bg-black/30 border border-white/15 px-3 py-2 text-sm text-white outline-none focus:border-sky-400"
          />
        </div>
        <div>
          <label className="block text-xs text-white/60 mb-1">Password</label>
          <input
            type="password" required minLength={6} value={password} onChange={(e) => setPassword(e.target.value)}
            className="w-full rounded-lg bg-black/30 border border-white/15 px-3 py-2 text-sm text-white outline-none focus:border-sky-400"
          />
        </div>
        <div>
          <label className="block text-xs text-white/60 mb-1">I am a</label>
          <select
            value={role} onChange={(e) => setRole(e.target.value)}
            className="w-full rounded-lg bg-black/30 border border-white/15 px-3 py-2 text-sm text-white outline-none focus:border-sky-400"
          >
            <option value="CUSTOMER">Customer (applying for a loan)</option>
            <option value="OFFICER">Loan Officer</option>
          </select>
        </div>
        <button
          type="submit" disabled={loading}
          className="w-full rounded-lg bg-sky-500 hover:bg-sky-400 disabled:opacity-50 text-black font-medium py-2 text-sm transition"
        >
          {loading ? 'Creating account...' : 'Sign up'}
        </button>
        <p className="text-xs text-white/50 text-center">
          Already have an account? <Link to="/login" className="text-sky-300 hover:underline">Log in</Link>
        </p>
      </form>
    </div>
  )
}
