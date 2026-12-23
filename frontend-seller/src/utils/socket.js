import { ElNotification } from 'element-plus'

let ws = null
let manualClose = false
let reconnectTimer = null
let reconnectAttempts = 0
let notifyCount = 0
const listeners = []

function socketBase() {
  return import.meta.env.VITE_WS_URL
    || (import.meta.env.DEV ? 'ws://localhost:8080/ws' : `${location.protocol === 'https:' ? 'wss:' : 'ws:'}//${location.host}/ws`)
}

export function getNotifyCount() {
  return notifyCount
}

export function onNotify(fn) {
  listeners.push(fn)
}

function scheduleReconnect() {
  if (reconnectTimer || manualClose || !localStorage.getItem('token')) return
  const delay = Math.min(30000, 2000 * Math.pow(2, reconnectAttempts))
  reconnectAttempts += 1
  reconnectTimer = setTimeout(() => {
    reconnectTimer = null
    connectSocket()
  }, delay)
}

export function connectSocket() {
  const token = localStorage.getItem('token')
  if (!token) return
  if (ws && (ws.readyState === WebSocket.OPEN || ws.readyState === WebSocket.CONNECTING)) return
  manualClose = false
  ws = new WebSocket(`${socketBase()}?token=${token}`)

  ws.onopen = () => {
    reconnectAttempts = 0
  }
  ws.onmessage = (event) => {
    try {
      const data = JSON.parse(event.data)
      if (data.type === 'new_order') {
        notifyCount++
        listeners.forEach((fn) => fn(notifyCount))
        ElNotification({
          title: '新订单提醒',
          message: `${data.msg || '您收到一条新订单！'}（订单 #${data.orderId}）`,
          type: 'success',
          duration: 5000
        })
      } else if (data.type === 'completed') {
        ElNotification({
          title: '订单已完成',
          message: `${data.msg || '买家已确认收货'}（订单 #${data.orderId}）`,
          type: 'info',
          duration: 5000
        })
      }
      // 通知当前页面刷新订单/消息列表
      window.dispatchEvent(new CustomEvent('socket-message', { detail: data }))
    } catch (e) {
      // 忽略非 JSON 消息
    }
  }
  ws.onerror = () => {
    if (ws) {
      try { ws.close() } catch (e) { /* ignore */ }
    }
  }
  ws.onclose = () => {
    ws = null
    scheduleReconnect()
  }
}

export function resetNotify() {
  notifyCount = 0
  listeners.forEach((fn) => fn(notifyCount))
}

export function closeSocket() {
  manualClose = true
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
  if (ws) {
    ws.close()
    ws = null
  }
}