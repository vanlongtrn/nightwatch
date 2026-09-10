import { useEffect, useRef, useState } from 'react'
import { useParams } from 'react-router-dom'
import Hls from 'hls.js'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import { createStompClient, subscribeJson } from '../api/stomp'
import type { Client } from '@stomp/stompjs'

type Movienight = { id: string; name: string; peerTubeVideoId: string | null; hostUsername: string | null }
type Video = { uuid: string; name: string; hlsUrl: string | null }
type PlaybackEvent = { type: 'PLAY' | 'PAUSE' | 'SEEK' | 'JOIN' | 'LEAVE'; positionSeconds: number | null; username: string | null }

const EVENT_SUPPRESS_MS = 500

export default function WatchParty() {
  const { id } = useParams<{ id: string }>()
  const { username } = useAuth()
  const videoRef = useRef<HTMLVideoElement | null>(null)
  const clientRef = useRef<Client | null>(null)
  const suppressUntil = useRef(0)
  const [movienight, setMovienight] = useState<Movienight | null>(null)
  const [video, setVideo] = useState<Video | null>(null)
  const [log, setLog] = useState<string[]>([])
  const [inRoom, setInRoom] = useState<string[]>([])
  const [needsGesture, setNeedsGesture] = useState(false)

  const isHost = movienight?.hostUsername === username

  useEffect(() => {
    if (!id) return
    api.get<Movienight>(`/movienights/${id}`).then(async (r) => {
      setMovienight(r.data)
      if (r.data.peerTubeVideoId) {
        const v = await api.get<Video>(`/peertube/videos/${r.data.peerTubeVideoId}`)
        setVideo(v.data)
      }
    })
  }, [id])

  useEffect(() => {
    if (!video?.hlsUrl || !videoRef.current) return
    const el = videoRef.current
    let hls: Hls | null = null
    if (Hls.isSupported()) {
      hls = new Hls()
      hls.loadSource(video.hlsUrl)
      hls.attachMedia(el)
    } else if (el.canPlayType('application/vnd.apple.mpegurl')) {
      el.src = video.hlsUrl
    }
    return () => { hls?.destroy() }
  }, [video])

  useEffect(() => {
    if (!id) return
    const client = createStompClient()
    clientRef.current = client
    client.onConnect = () => {
      subscribeJson<PlaybackEvent>(client, `/topic/watchparty/${id}`, handleRemote)
      client.publish({ destination: `/app/watchparty/${id}/join`, body: '{}' })
    }
    client.activate()
    return () => {
      if (client.connected) {
        client.publish({ destination: `/app/watchparty/${id}/leave`, body: '{}' })
      }
      client.deactivate()
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id])

  const handleRemote = (event: PlaybackEvent) => {
    if (event.type === 'JOIN') {
      if (event.username) setInRoom((prev) => (prev.includes(event.username!) ? prev : [...prev, event.username!]))
      return
    }
    if (event.type === 'LEAVE') {
      setInRoom((prev) => prev.filter((u) => u !== event.username))
      return
    }
    setLog((prev) => [`${event.type} ${event.username ?? ''}${event.positionSeconds != null ? ' @' + event.positionSeconds.toFixed(1) + 's' : ''}`, ...prev].slice(0, 20))
    if (event.username === username) return
    const el = videoRef.current
    if (!el) return
    suppressUntil.current = Date.now() + EVENT_SUPPRESS_MS
    if (event.type === 'PLAY') {
      if (event.positionSeconds != null) el.currentTime = event.positionSeconds
      el.play().catch(() => setNeedsGesture(true))
    } else if (event.type === 'PAUSE') {
      if (event.positionSeconds != null) el.currentTime = event.positionSeconds
      el.pause()
    } else if (event.type === 'SEEK' && event.positionSeconds != null) {
      el.currentTime = event.positionSeconds
    }
  }

  const send = (kind: 'play' | 'pause' | 'seek') => {
    if (!isHost || !clientRef.current?.connected || !id) return
    if (Date.now() < suppressUntil.current) return
    clientRef.current.publish({
      destination: `/app/watchparty/${id}/${kind}`,
      body: JSON.stringify({ positionSeconds: videoRef.current?.currentTime ?? 0 }),
    })
  }

  useEffect(() => {
    const el = videoRef.current
    if (!el || !isHost) return
    const onPlay = () => send('play')
    const onPause = () => send('pause')
    const onSeeked = () => send('seek')
    el.addEventListener('play', onPlay)
    el.addEventListener('pause', onPause)
    el.addEventListener('seeked', onSeeked)
    return () => {
      el.removeEventListener('play', onPlay)
      el.removeEventListener('pause', onPause)
      el.removeEventListener('seeked', onSeeked)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isHost, video])

  if (!movienight) return <div className="muted">Lade…</div>
  if (!movienight.peerTubeVideoId) return <div className="card">Kein Film hinterlegt.</div>
  if (!video?.hlsUrl) return <div className="muted">Lade Video…</div>

  return (
    <div style={{ display: 'grid', gridTemplateColumns: '1fr 280px', gap: 16 }}>
      <div className="stack">
        <div className="row" style={{ justifyContent: 'space-between' }}>
          <h1>{movienight.name}</h1>
          <span className="muted">{isHost ? 'Du bist Host' : 'Du schaust mit'}</span>
        </div>
        <div style={{ position: 'relative' }}>
          <video ref={videoRef} controls={isHost} playsInline style={{ width: '100%', background: 'black', display: 'block' }} />
          {needsGesture && (
            <button
              className="primary"
              onClick={() => { videoRef.current?.play(); setNeedsGesture(false) }}
              style={{ position: 'absolute', inset: 0, margin: 'auto', width: 220, height: 44 }}
            >
              ▶ Mitschauen starten
            </button>
          )}
        </div>
        {!isHost && <div className="muted">Nur der Host kann steuern.</div>}
      </div>
      <div className="stack">
        <div className="card stack">
          <h2>Im Raum</h2>
          {inRoom.length === 0 && <div className="muted">Niemand.</div>}
          {inRoom.map((u) => <div key={u}>{u}</div>)}
        </div>
        <div className="card stack">
          <h2>Ereignisse</h2>
          {log.length === 0 && <div className="muted">Noch keine.</div>}
          {log.map((line, i) => <div key={i} className="muted" style={{ fontSize: 12 }}>{line}</div>)}
        </div>
      </div>
    </div>
  )
}
