import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    try {
      await login(username, password)
      navigate('/movienights')
    } catch {
      setError('Ungültige Zugangsdaten')
    }
  }

  return (
    <div style={{ maxWidth: 360, margin: '80px auto' }}>
      <div className="card stack">
        <h2>Login</h2>
        <form className="stack" onSubmit={submit}>
          <label>Benutzername
            <input value={username} onChange={(e) => setUsername(e.target.value)} required />
          </label>
          <label>Passwort
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          </label>
          {error && <div style={{ color: 'var(--danger)' }}>{error}</div>}
          <button type="submit" className="primary">Einloggen</button>
        </form>
        <div className="muted">Noch keinen Account? <Link to="/register">Registrieren</Link></div>
      </div>
    </div>
  )
}
