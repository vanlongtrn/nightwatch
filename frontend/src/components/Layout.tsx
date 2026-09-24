import { Link, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import NotificationToaster from './NotificationToaster'

export default function Layout() {
  const { username, role, logout } = useAuth()
  const navigate = useNavigate()

  return (
    <div style={{ minHeight: '100%', display: 'flex', flexDirection: 'column' }}>
      <header
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          padding: '0 24px',
          height: 56,
          borderBottom: '1px solid var(--border)',
          background: 'var(--surface)',
          position: 'sticky',
          top: 0,
          zIndex: 10,
        }}
      >
        <Link to="/" style={{ fontWeight: 600, fontSize: 16, display: 'flex', alignItems: 'center', gap: 8, letterSpacing: '-0.01em' }}>
          <span aria-hidden>🌙</span> NightWatch
        </Link>
        <nav style={{ display: 'flex', gap: 20, alignItems: 'center' }}>
          {username ? (
            <>
              <Link to="/movienights" className="muted">Filmabende</Link>
              {role === 'ADMIN' && <Link to="/admin" className="muted">Admin</Link>}
              <span style={{ color: 'var(--text)', fontWeight: 500 }}>{username}</span>
              <button onClick={() => { logout(); navigate('/login') }}>Logout</button>
            </>
          ) : (
            <>
              <Link to="/login" className="muted">Login</Link>
              <Link to="/register"><button className="primary">Registrieren</button></Link>
            </>
          )}
        </nav>
      </header>
      <main style={{ flex: 1, padding: '24px', maxWidth: 1200, margin: '0 auto', width: '100%' }}>
        <Outlet />
      </main>
      <NotificationToaster />
    </div>
  )
}
