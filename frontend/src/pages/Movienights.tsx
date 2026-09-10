import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'

type Movienight = {
  id: string
  name: string
  date: string
  location: string
  isPrivate: boolean
}

export default function Movienights() {
  const [items, setItems] = useState<Movienight[]>([])

  useEffect(() => {
    api.get<Movienight[]>('/movienights').then((r) => setItems(r.data)).catch(() => {})
  }, [])

  return (
    <div className="stack">
      <div className="row" style={{ justifyContent: 'space-between' }}>
        <h1>Filmabende</h1>
        <Link to="/movienights/new"><button className="primary">Neu anlegen</button></Link>
      </div>
      {items.length === 0 && <div className="muted">Noch keine Filmabende.</div>}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: 12 }}>
        {items.map((m) => (
          <Link key={m.id} to={`/movienights/${m.id}`} style={{ textDecoration: 'none' }}>
            <div className="card stack" style={{ cursor: 'pointer' }}>
              <h2>{m.name}</h2>
              <div className="muted">{new Date(m.date).toLocaleString('de-DE')}</div>
              <div className="muted">{m.location}</div>
              {m.isPrivate && <span className="muted">Privat</span>}
            </div>
          </Link>
        ))}
      </div>
    </div>
  )
}
