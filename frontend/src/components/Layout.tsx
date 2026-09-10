import { Link, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function Layout() {
  const { username, logout } = useAuth()
  const navigate = useNavigate()

  return (
    <div style={{ minHeight: '100%', display: 'flex', flexDirection: 'column' }}>
      <header
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          padding: '12px 24px',
          borderBottom: '1px solid var(--border)',
          background: 'var(--surface)',
        }}
      >
        <Link to="/" style={{ fontWeight: 500, fontSize: 16 }}>NightWatch</Link>
        <nav style={{ display: 'flex', gap: 16, alignItems: 'center' }}>
          {username ? (
            <>
              <Link to="/movienights">Filmabende</Link>
              <Link to="/activity">Activity</Link>
              <span className="muted">{username}</span>
              <button onClick={() => { logout(); navigate('/login') }}>Logout</button>
            </>
          ) : (
            <>
              <Link to="/login">Login</Link>
              <Link to="/register">Registrieren</Link>
            </>
          )}
        </nav>
      </header>
      <main style={{ flex: 1, padding: '24px', maxWidth: 1200, margin: '0 auto', width: '100%' }}>
        <Outlet />
      </main>
    </div>
  )
}
