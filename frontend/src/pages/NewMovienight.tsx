import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api/client'

type PeerTubeVideo = { uuid: string; name: string }

export default function NewMovienight() {
  const navigate = useNavigate()
  const [name, setName] = useState('')
  const [date, setDate] = useState('')
  const [location, setLocation] = useState('')
  const [information, setInformation] = useState('')
  const [isPrivate, setIsPrivate] = useState(false)
  const [peerTubeVideoId, setPeerTubeVideoId] = useState('')
  const [videos, setVideos] = useState<PeerTubeVideo[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.get<PeerTubeVideo[]>('/peertube/videos').then((r) => setVideos(r.data)).catch(() => {})
  }, [])

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    try {
      await api.post('/movienights', {
        name,
        date: formatDate(date),
        location,
        information,
        isPrivate,
        peerTubeVideoId: peerTubeVideoId || null,
      })
      navigate('/movienights')
    } catch {
      setError('Konnte nicht angelegt werden. Prüfe die Eingaben.')
    }
  }

  return (
    <div style={{ maxWidth: 520 }}>
      <h1>Neuer Filmabend</h1>
      <div className="card">
        <form className="stack" onSubmit={submit}>
          <label>Titel
            <input value={name} onChange={(e) => setName(e.target.value)} required />
          </label>
          <label>Datum & Uhrzeit
            <input type="datetime-local" value={date} onChange={(e) => setDate(e.target.value)} required />
          </label>
          <label>Ort
            <input value={location} onChange={(e) => setLocation(e.target.value)} required />
          </label>
          <label>Beschreibung
            <textarea value={information} onChange={(e) => setInformation(e.target.value)} rows={3} />
          </label>
          <label>Film (aus PeerTube)
            <select value={peerTubeVideoId} onChange={(e) => setPeerTubeVideoId(e.target.value)}>
              <option value="">— kein Film —</option>
              {videos.map((v) => (
                <option key={v.uuid} value={v.uuid}>{v.name}</option>
              ))}
            </select>
          </label>
          <label className="row" style={{ gap: 8 }}>
            <input
              type="checkbox"
              style={{ width: 'auto' }}
              checked={isPrivate}
              onChange={(e) => setIsPrivate(e.target.checked)}
            />
            <span>Privat (Beitritt nur mit Genehmigung)</span>
          </label>
          {error && <div style={{ color: 'var(--danger)' }}>{error}</div>}
          <div className="row">
            <button type="submit" className="primary">Anlegen</button>
            <button type="button" onClick={() => navigate('/movienights')}>Abbrechen</button>
          </div>
        </form>
      </div>
    </div>
  )
}

// datetime-local liefert "2026-09-08T20:00", Backend erwartet "08.09.2026 20:00"
function formatDate(local: string): string {
  if (!local) return ''
  const [d, t] = local.split('T')
  const [yyyy, mm, dd] = d.split('-')
  const [hh, mi] = t.split(':')
  return `${dd}.${mm}.${yyyy} ${hh}:${mi}`
}
