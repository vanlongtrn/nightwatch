import { useEffect, useState } from 'react'
import { useAuth } from '../auth/AuthContext'
import { createStompClient, subscribeJson } from '../api/stomp'

type Toast = { id: number; text: string }

export default function NotificationToaster() {
  const { token } = useAuth()
  const [toasts, setToasts] = useState<Toast[]>([])

  useEffect(() => {
    if (!token) return
    const client = createStompClient()
    client.onConnect = () => {
      subscribeJson<{ text: string }>(client, '/user/queue/notifications', (n) => {
        const id = Date.now() + Math.random()
        setToasts((prev) => [...prev, { id, text: n.text }])
        setTimeout(() => setToasts((prev) => prev.filter((t) => t.id !== id)), 6000)
      })
    }
    client.activate()
    return () => { client.deactivate() }
  }, [token])

  return (
    <div style={{ position: 'fixed', bottom: 16, right: 16, display: 'flex', flexDirection: 'column', gap: 8, zIndex: 1000, maxWidth: 320 }}>
      {toasts.map((t) => (
        <div
          key={t.id}
          className="card"
          style={{ borderLeft: '3px solid var(--accent)', cursor: 'pointer' }}
          onClick={() => setToasts((prev) => prev.filter((x) => x.id !== t.id))}
        >
          {t.text}
        </div>
      ))}
    </div>
  )
}
