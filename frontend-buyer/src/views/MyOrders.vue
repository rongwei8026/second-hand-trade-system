<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import request from '../api/request'
import { showToast, showConfirmDialog } from 'vant'

const orders = ref([])
const messages = ref([])
const msgVisible = ref(false)
const statusMap = { 0: '待发货', 1: '已发货', 2: '已完成', 3: '已取消' }
const typeMap = { new_order: '新订单', shipped: '已发货', completed: '订单完成' }
const unread = computed(() => messages.value.filter((m) => m.isRead === 0).length)

async function loadOrders() {
  orders.value = await request.get('/order/buyer/list')
}

async function loadMessages() {
  messages.value = await request.get('/message/list')
}

async function loadAll() {
  await Promise.all([loadOrders(), loadMessages()])
}

function onSocketMessage() {
  loadAll()
}

async function confirmReceipt(order) {
  try {
    await showConfirmDialog({ title: '确认收货', message: '确认已经收到商品了吗？' })
  } catch (e) {
    return
  }
  await request.put(`/order/confirm/${order.id}`)
  showToast('已确认收货')
  await loadAll()
}

function openMessages() {
  msgVisible.value = true
  loadMessages()
}

async function readMessage(message) {
  if (message.isRead === 1) return
  await request.put(`/message/read/${message.id}`)
  message.isRead = 1
}

onMounted(() => {
  loadAll()
  window.addEventListener('socket-message', onSocketMessage)
})

onBeforeUnmount(() => {
  window.removeEventListener('socket-message', onSocketMessage)
})
</script>

<template>
  <div class="orders-page">
    <van-nav-bar title="我的订单" fixed placeholder>
      <template #right>
        <van-badge :content="unread" :hidden="unread === 0">
          <van-icon name="bell" size="20" @click="openMessages" />
        </van-badge>
      </template>
    </van-nav-bar>

    <van-empty v-if="!orders.length" description="暂无订单" />
    <div v-for="o in orders" :key="o.id" class="order-card">
      <div class="row">
        <span class="order-no">订单号：{{ o.orderNo }}</span>
        <span class="status" :class="'s' + o.status">{{ statusMap[o.status] }}</span>
      </div>
      <div v-for="it in o.items" :key="it.id" class="item">
        <span class="item-title">{{ it.productTitle }}</span>
        <span class="item-qty">￥{{ it.price }} × {{ it.quantity }}</span>
      </div>
      <div class="bottom">
        <span class="amount">合计 ￥{{ o.totalAmount }}</span>
        <van-button
          v-if="o.status === 1"
          size="small"
          type="primary"
          round
          @click="confirmReceipt(o)"
        >确认收货</van-button>
      </div>
      <div class="time">{{ o.createdAt }}</div>
    </div>

    <van-popup v-model:show="msgVisible" position="bottom" round :style="{ maxHeight: '70%' }">
      <div class="msg-panel">
        <div class="msg-title">消息通知<span v-if="unread" class="unread">（{{ unread }} 条未读）</span></div>
        <van-empty v-if="!messages.length" description="暂无消息" image-size="60" />
        <van-cell
          v-for="m in messages"
          :key="m.id"
          :title="m.content"
          :label="`${typeMap[m.type] || m.type} · 订单 #${m.orderId} · ${m.createdAt}`"
          :class="{ unread: m.isRead === 0 }"
          @click="readMessage(m)"
        >
          <template #value>
            <van-tag v-if="m.isRead === 0" type="danger">未读</van-tag>
            <van-tag v-else plain>已读</van-tag>
          </template>
        </van-cell>
      </div>
    </van-popup>

    <van-tabbar route>
      <van-tabbar-item replace to="/" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item replace to="/orders" icon="orders-o">我的订单</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<style scoped>
.orders-page { padding-bottom: 50px; }
.order-card { margin: 8px 12px; padding: 12px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,.08); background: #fff; }
.row { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
.order-no { font-size: 12px; color: #969799; }
.status { font-size: 13px; color: #1989fa; white-space: nowrap; }
.status.s0 { color: #ff976a; }
.status.s2 { color: #07c160; }
.item { display: flex; justify-content: space-between; margin-top: 8px; font-size: 14px; }
.item-title { flex: 1; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.item-qty { color: #646566; margin-left: 8px; white-space: nowrap; }
.bottom { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; }
.amount { color: #ee0a24; font-size: 16px; font-weight: 700; }
.time { color: #c8c9cc; font-size: 12px; margin-top: 6px; }
.msg-panel { padding: 12px 0 20px; }
.msg-title { font-weight: 600; font-size: 16px; padding: 4px 16px 10px; }
.unread { color: #ee0a24; }
.msg-panel .unread { background: #fff7f7; }
</style>