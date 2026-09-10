import { Client, type IMessage } from '@stomp/stompjs'

export function createStompClient(): Client {
  const token = localStorage.getItem('token') ?? ''
  const wsUrl = `${location.origin.replace(/^http/, 'ws')}/ws`
  const client = new Client({
    brokerURL: wsUrl,
    connectHeaders: { Authorization: `Bearer ${token}` },
    reconnectDelay: 3000,
    debug: (msg) => console.log('[STOMP]', msg),
  })
  client.onConnect = () => console.log('[STOMP] connected')
  client.onStompError = (frame) => console.error('[STOMP] error', frame.headers['message'], frame.body)
  client.onWebSocketError = (e) => console.error('[STOMP] ws error', e)
  return client
}

export type Handler<T> = (payload: T) => void

export function subscribeJson<T>(client: Client, destination: string, handler: Handler<T>) {
  return client.subscribe(destination, (msg: IMessage) => {
    try {
      handler(JSON.parse(msg.body) as T)
    } catch {}
  })
}
