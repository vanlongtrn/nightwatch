import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    try {
      await register(username, email, password)
      navigate('/movienights')
    } catch {
      setError('Registrierung fehlgeschlagen (Benutzername vergeben?)')
    }
  }

  return (
    <div style={{ maxWidth: 360, margin: '80px auto' }}>
      <div className="card stack">
        <h2>Registrieren</h2>
        <form className="stack" onSubmit={submit}>
          <label>Benutzername
            <input value={username} onChange={(e) => setUsername(e.target.value)} required />
          </label>
          <label>E-Mail
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </label>
          <label>Passwort
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          </label>
          {error && <div style={{ color: 'var(--danger)' }}>{error}</div>}
          <button type="submit" className="primary">Account anlegen</button>
        </form>
        <div className="muted">Schon einen Account? <Link to="/login">Einloggen</Link></div>
      </div>
    </div>
  )
}
