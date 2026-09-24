import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'

type UserView = { username: string; role: string; email: string }
type Movienight = { id: string; name: string; hostUsername: string | null; isPrivate: boolean }

export default function Admin() {
  const [users, setUsers] = useState<UserView[]>([])
  const [movienights, setMovienights] = useState<Movienight[]>([])

  const load = () => {
    api.get<UserView[]>('/admin/users').then((r) => setUsers(r.data)).catch(() => {})
    api.get<Movienight[]>('/movienights').then((r) => setMovienights(r.data)).catch(() => {})
  }

  useEffect(() => { load() }, [])

  const deleteUser = async (username: string) => {
    if (!confirm(`User "${username}" löschen?`)) return
    await api.delete(`/admin/users/${username}`)
    load()
  }

  const deleteMovienight = async (id: string) => {
    if (!confirm('Filmabend löschen?')) return
    await api.delete(`/movienights/${id}`)
    load()
  }

  return (
    <div className="stack">
      <h1>Admin</h1>

      <div className="card stack">
        <h2>Alle Nutzer ({users.length})</h2>
        {users.map((u) => (
          <div key={u.username} className="row" style={{ justifyContent: 'space-between' }}>
            <span>{u.username} <span className="muted" style={{ fontSize: 12 }}>{u.role} · {u.email}</span></span>
            {u.role !== 'ADMIN' && <button onClick={() => deleteUser(u.username)}>Löschen</button>}
          </div>
        ))}
      </div>

      <div className="card stack">
        <h2>Alle Filmabende ({movienights.length})</h2>
        {movienights.map((m) => (
          <div key={m.id} className="row" style={{ justifyContent: 'space-between' }}>
            <span>
              <Link to={`/movienights/${m.id}`}>{m.name}</Link>{' '}
              <span className="muted" style={{ fontSize: 12 }}>Host: {m.hostUsername} · {m.isPrivate ? 'Privat' : 'Öffentlich'}</span>
            </span>
            <div className="row">
              <Link to={`/movienights/${m.id}/edit`}><button>Bearbeiten</button></Link>
              <button onClick={() => deleteMovienight(m.id)}>Löschen</button>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
