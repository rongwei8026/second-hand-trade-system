import { ElNotification } from 'element-plus'

let ws = null
let notifyCount = 0
const listeners = []

export function getNotifyCount() {
  return notifyCount
}

export function onNotify(fn) {
  listeners.push(fn)
}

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
      if (data.type === 'new_order') {
        notifyCount++
        listeners.forEach((fn) => fn(notifyCount))
        ElNotification({
          title: '新订单提醒',
          message: data.msg || '您收到一条新订单！',
          type: 'success',
          duration: 5000
        })
      }
    } catch (e) {
      // 忽略非 JSON 消息
    }
  }
  ws.onclose = () => {
    ws = null
  }
}

export function resetNotify() {
  notifyCount = 0
  listeners.forEach((fn) => fn(notifyCount))
}

export function closeSocket() {
  if (ws) {
    ws.close()
    ws = null
  }
}
