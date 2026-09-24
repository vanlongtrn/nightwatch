import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'

type Movienight = {
  id: string
  name: string
  date: string
  location: string
  isPrivate: boolean
  peerTubeVideoId: string | null
}

type Video = { name: string; thumbnailUrl: string | null }

export default function Movienights() {
  const [items, setItems] = useState<Movienight[]>([])
  const [videos, setVideos] = useState<Record<string, Video>>({})

  useEffect(() => {
    api.get<Movienight[]>('/movienights').then((r) => {
      setItems(r.data)
      r.data.forEach((m) => {
        if (m.peerTubeVideoId) {
          api.get<Video>(`/peertube/videos/${m.peerTubeVideoId}`)
            .then((v) => setVideos((prev) => ({ ...prev, [m.peerTubeVideoId!]: v.data })))
            .catch(() => {})
        }
      })
    }).catch(() => {})
  }, [])

  return (
    <div className="stack">
      <div className="row" style={{ justifyContent: 'space-between' }}>
        <h1>Filmabende</h1>
        <Link to="/movienights/new"><button className="primary">Neu anlegen</button></Link>
      </div>
      {items.length === 0 && <div className="muted">Noch keine Filmabende.</div>}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: 12 }}>
        {items.map((m) => {
          const video = m.peerTubeVideoId ? videos[m.peerTubeVideoId] : undefined
          return (
            <Link key={m.id} to={`/movienights/${m.id}`} style={{ textDecoration: 'none' }}>
              <div className="card stack" style={{ cursor: 'pointer', padding: 0, overflow: 'hidden' }}>
                {video?.thumbnailUrl && (
                  <img src={video.thumbnailUrl} alt={video.name} style={{ width: '100%', aspectRatio: '16/9', objectFit: 'cover' }} />
                )}
                <div className="stack" style={{ padding: 16 }}>
                  <div className="row" style={{ justifyContent: 'space-between', alignItems: 'flex-start' }}>
                    <h2 style={{ margin: 0 }}>{m.name}</h2>
                    <span className={`badge${m.isPrivate ? '' : ' accent'}`}>{m.isPrivate ? 'Privat' : 'Öffentlich'}</span>
                  </div>
                  {video?.name && <div className="muted">🎬 {video.name}</div>}
                  <div className="muted" style={{ fontSize: 13 }}>{new Date(m.date).toLocaleString('de-DE')} · {m.location}</div>
                </div>
              </div>
            </Link>
          )
        })}
      </div>
    </div>
  )
}
