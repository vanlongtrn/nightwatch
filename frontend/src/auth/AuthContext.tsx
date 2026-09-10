import { createContext, useContext, useEffect, useState, type ReactNode } from 'react'
import { api } from '../api/client'

type AuthState = {
  username: string | null
  role: string | null
  token: string | null
}

type AuthContextValue = AuthState & {
  login: (username: string, password: string) => Promise<void>
  register: (username: string, email: string, password: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<AuthState>({
    username: localStorage.getItem('username'),
    role: localStorage.getItem('role'),
    token: localStorage.getItem('token'),
  })

  useEffect(() => {
    if (state.token) localStorage.setItem('token', state.token)
    else localStorage.removeItem('token')
    if (state.username) localStorage.setItem('username', state.username)
    if (state.role) localStorage.setItem('role', state.role)
  }, [state])

  const store = (data: { token: string; username: string; role: string }) => {
    setState({ token: data.token, username: data.username, role: data.role })
  }

  const login = async (username: string, password: string) => {
    const { data } = await api.post('/auth/login', { username, password })
    store(data)
  }

  const register = async (username: string, email: string, password: string) => {
    const { data } = await api.post('/auth/register', { username, email, password })
    store(data)
  }

  const logout = () => {
    setState({ username: null, role: null, token: null })
    localStorage.clear()
  }

  return (
    <AuthContext.Provider value={{ ...state, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth outside AuthProvider')
  return ctx
}
