import { createContext, useContext, useState, useCallback } from 'react'
import client from '../api/client'

const AuthContext = createContext(null)

function loadUser() {
  const raw = localStorage.getItem('smartbank_user')
  return raw ? JSON.parse(raw) : null
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(loadUser)

  const persist = (data) => {
    localStorage.setItem('smartbank_token', data.token)
    localStorage.setItem('smartbank_user', JSON.stringify({
      fullName: data.fullName,
      email: data.email,
      role: data.role,
    }))
    setUser({ fullName: data.fullName, email: data.email, role: data.role })
  }

  const login = useCallback(async (email, password) => {
    const { data } = await client.post('/auth/login', { email, password })
    persist(data)
    return data
  }, [])

  const signup = useCallback(async (fullName, email, password, role) => {
    const { data } = await client.post('/auth/signup', { fullName, email, password, role })
    persist(data)
    return data
  }, [])

  const logout = useCallback(() => {
    localStorage.removeItem('smartbank_token')
    localStorage.removeItem('smartbank_user')
    setUser(null)
  }, [])

  return (
    <AuthContext.Provider value={{ user, login, signup, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
