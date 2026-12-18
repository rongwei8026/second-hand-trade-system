import { showNotify } from 'vant'

let ws = null

export function connectSocket() {
  const token = localStorage.getItem('token')
  if (!token) return
  if (ws && ws.readyState === WebSocket.OPEN) return
  const base = import.meta.env.VITE_WS_URL
    || (import.meta.env.DEV ? 'ws://localhost:8080/ws' : `${location.protocol === 'https:' ? 'wss:' : 'ws:'}//${location.host}/ws`)
  ws = new WebSocket(`${base}?token=${token}`)

  ws.onmessage = (event) => {
    try {
      const data = JSON.parse(event.data)
      if (data.type === 'shipped') {
        showNotify({ type: 'primary', message: data.msg || '您的订单已发货！' })
      }
    } catch (e) {
      // 忽略非 JSON 消息
    }
  }
  ws.onclose = () => {
    ws = null
  }
}

export function closeSocket() {
  if (ws) {
    ws.close()
    ws = null
  }
}
