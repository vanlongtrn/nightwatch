import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'

type Movienight = {
  id: string
  name: string
  date: string
  location: string
  information: string
  isPrivate: boolean
  peerTubeVideoId: string | null
  hostUsername: string | null
}

type JoinRequest = { id: string; user: { username: string }; status: string }
type Participant = { username: string; isHost: boolean }
type Video = { uuid: string; name: string; description: string | null; duration: number | null; thumbnailUrl: string | null }

export default function MovienightDetail() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const { username, role } = useAuth()
  const [item, setItem] = useState<Movienight | null>(null)
  const [requests, setRequests] = useState<JoinRequest[]>([])
  const [participants, setParticipants] = useState<Participant[]>([])
  const [myStatus, setMyStatus] = useState<string | null>(null)
  const [video, setVideo] = useState<Video | null>(null)

  const isAdmin = role === 'ADMIN'
  const isHost = item?.hostUsername === username || isAdmin

  const load = () => {
    api.get<Movienight>(`/movienights/${id}`).then((r) => {
      setItem(r.data)
      if (r.data.peerTubeVideoId) {
        api.get<Video>(`/peertube/videos/${r.data.peerTubeVideoId}`).then((v) => setVideo(v.data)).catch(() => {})
      }
    }).catch(() => {})
    api.get<Participant[]>(`/movienights/${id}/participants`).then((r) => setParticipants(r.data)).catch(() => {})
    api.get<{ status: string | null }>(`/movienights/${id}/join-requests/mine`).then((r) => setMyStatus(r.data.status)).catch(() => {})
    if (isHost) {
      api.get<JoinRequest[]>(`/movienights/${id}/join-requests`).then((r) => setRequests(r.data)).catch(() => {})
    }
  }

  useEffect(() => { load() /* eslint-disable-next-line react-hooks/exhaustive-deps */ }, [id, isHost])

  const requestJoin = async () => {
    try {
      await api.post(`/movienights/${id}/join-requests`)
      load()
    } catch { /* ignore */ }
  }

  const decide = async (requestId: string, accept: boolean) => {
    await api.put(`/join-requests/${requestId}/${accept ? 'accept' : 'reject'}`)
    load()
  }

  const del = async () => {
    if (!confirm('Filmabend wirklich löschen?')) return
    await api.delete(`/movienights/${id}`)
    navigate('/movienights')
  }

  const removeParticipant = async (user: string) => {
    await api.delete(`/movienights/${id}/participants/${user}`)
    load()
  }

  if (!item) return <div className="muted">Lade…</div>

  return (
    <div style={{ display: 'grid', gridTemplateColumns: '1fr 260px', gap: 16 }}>
      <div className="stack">
        <div className="row" style={{ justifyContent: 'space-between' }}>
          <h1>{item.name}</h1>
          {isHost && (
            <div className="row">
              <Link to={`/movienights/${item.id}/edit`}><button>Bearbeiten</button></Link>
              <button onClick={del}>Löschen</button>
            </div>
          )}
        </div>
        <div className="card stack">
          <div><span className="muted">Datum: </span>{new Date(item.date).toLocaleString('de-DE')}</div>
          <div><span className="muted">Ort: </span>{item.location}</div>
          {item.information && <div><span className="muted">Beschreibung: </span>{item.information}</div>}
          {item.hostUsername && <div><span className="muted">Host: </span>{item.hostUsername}</div>}
          <div><span className="muted">Sichtbarkeit: </span>{item.isPrivate ? 'Privat' : 'Öffentlich'}</div>
        </div>

        {item.peerTubeVideoId && (
          <div className="card stack">
            <h2>Film</h2>
            {video ? (
              <div className="row" style={{ alignItems: 'flex-start', gap: 12 }}>
                {video.thumbnailUrl && (
                  <img src={video.thumbnailUrl} alt={video.name} style={{ width: 160, borderRadius: 'var(--radius)' }} />
                )}
                <div className="stack" style={{ flex: 1 }}>
                  <strong>{video.name}</strong>
                  {video.duration != null && <div className="muted">{Math.floor(video.duration / 60)} Min</div>}
                  {video.description && <div className="muted" style={{ fontSize: 13 }}>{video.description}</div>}
                </div>
              </div>
            ) : (
              <div className="muted">Film wird geladen…</div>
            )}
            {(isHost || myStatus === 'ACCEPTED') && (
              <button className="primary" onClick={() => navigate(`/watchparty/${item.id}`)}>
                In den Warteraum
              </button>
            )}
          </div>
        )}

        {!isHost && (
          <div className="card stack">
            <h2>{myStatus === 'ACCEPTED' ? 'Beigetreten' : 'Beitreten'}</h2>
            {myStatus === 'ACCEPTED' ? (
              <div className="muted">Du bist Teilnehmer. Du kannst in den Warteraum.</div>
            ) : myStatus === 'PENDING' ? (
              <div className="muted">Anfrage gesendet — wartet auf Genehmigung durch den Host.</div>
            ) : (
              <>
                <div className="muted">
                  {myStatus === 'REJECTED' ? 'Deine Anfrage wurde abgelehnt.' : item.isPrivate ? 'Der Host muss deine Anfrage genehmigen.' : 'Öffentlicher Filmabend.'}
                </div>
                <button className="primary" onClick={requestJoin}>
                  {myStatus === 'REJECTED' ? 'Erneut anfragen' : 'Beitrittsanfrage senden'}
                </button>
              </>
            )}
          </div>
        )}

        {isHost && requests.length > 0 && (
          <div className="card stack">
            <h2>Offene Anfragen</h2>
            {requests.map((r) => (
              <div key={r.id} className="row" style={{ justifyContent: 'space-between' }}>
                <span>{r.user.username}</span>
                <div className="row">
                  <button className="primary" onClick={() => decide(r.id, true)}>Annehmen</button>
                  <button onClick={() => decide(r.id, false)}>Ablehnen</button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      <div className="card stack">
        <h2>Teilnehmer</h2>
        {participants.length === 0 && <div className="muted">Noch niemand.</div>}
        {participants.map((p) => (
          <div key={p.username} className="row" style={{ justifyContent: 'space-between' }}>
            <span>{p.username}{p.isHost && <span className="muted" style={{ fontSize: 12 }}> (Host)</span>}</span>
            {isHost && !p.isHost && <button onClick={() => removeParticipant(p.username)}>Entfernen</button>}
          </div>
        ))}
      </div>
    </div>
  )
}
