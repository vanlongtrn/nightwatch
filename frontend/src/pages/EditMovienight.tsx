import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { api } from '../api/client'

type Movienight = {
  id: string
  name: string
  date: string
  location: string
  information: string
  isPrivate: boolean
  peerTubeVideoId: string | null
}

type PeerTubeVideo = { uuid: string; name: string }

export default function EditMovienight() {
  const { id } = useParams<{ id: string }>()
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
    if (!id) return
    api.get<Movienight>(`/movienights/${id}`).then((r) => {
      setName(r.data.name)
      setDate(toLocalInput(r.data.date))
      setLocation(r.data.location)
      setInformation(r.data.information || '')
      setIsPrivate(r.data.isPrivate)
      setPeerTubeVideoId(r.data.peerTubeVideoId || '')
    })
    api.get<PeerTubeVideo[]>('/peertube/videos').then((r) => setVideos(r.data)).catch(() => {})
  }, [id])

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    try {
      await api.put(`/movienights/${id}`, {
        name,
        date: formatDate(date),
        location,
        information,
        isPrivate,
        peerTubeVideoId: peerTubeVideoId || null,
      })
      navigate(`/movienights/${id}`)
    } catch {
      setError('Speichern fehlgeschlagen.')
    }
  }

  return (
    <div style={{ maxWidth: 520 }}>
      <h1>Filmabend bearbeiten</h1>
      <div className="card">
        <form className="stack" onSubmit={submit}>
          <label>Titel<input value={name} onChange={(e) => setName(e.target.value)} required /></label>
          <label>Datum & Uhrzeit<input type="datetime-local" value={date} onChange={(e) => setDate(e.target.value)} required /></label>
          <label>Ort<input value={location} onChange={(e) => setLocation(e.target.value)} required /></label>
          <label>Beschreibung<textarea value={information} onChange={(e) => setInformation(e.target.value)} rows={3} /></label>
          <label>Film (aus PeerTube)
            <select value={peerTubeVideoId} onChange={(e) => setPeerTubeVideoId(e.target.value)}>
              <option value="">— kein Film —</option>
              {videos.map((v) => <option key={v.uuid} value={v.uuid}>{v.name}</option>)}
            </select>
          </label>
          <label className="row" style={{ gap: 8 }}>
            <input type="checkbox" style={{ width: 'auto' }} checked={isPrivate} onChange={(e) => setIsPrivate(e.target.checked)} />
            <span>Privat</span>
          </label>
          {error && <div style={{ color: 'var(--danger)' }}>{error}</div>}
          <div className="row">
            <button type="submit" className="primary">Speichern</button>
            <button type="button" onClick={() => navigate(`/movienights/${id}`)}>Abbrechen</button>
          </div>
        </form>
      </div>
    </div>
  )
}

function formatDate(local: string): string {
  if (!local) return ''
  const [d, t] = local.split('T')
  const [yyyy, mm, dd] = d.split('-')
  const [hh, mi] = t.split(':')
  return `${dd}.${mm}.${yyyy} ${hh}:${mi}`
}

function toLocalInput(iso: string): string {
  const d = new Date(iso)
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
}
