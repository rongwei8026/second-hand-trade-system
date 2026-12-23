<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { connectSocket, closeSocket } from './utils/socket'
import request from './api/request'

const route = useRoute()
const router = useRouter()
const messages = ref([])
const drawerVisible = ref(false)

const isLogin = computed(() => route.name === 'login')
const unread = computed(() => messages.value.filter((m) => m.isRead === 0).length)
const typeLabel = { new_order: '新订单', shipped: '已发货', completed: '订单已完成' }

async function loadMessages() {
  if (!localStorage.getItem('token')) return
  try {
    messages.value = await request.get('/message/list')
  } catch (e) {
    // 401 等错误已由请求拦截器统一提示
  }
}

function openMessages() {
  drawerVisible.value = true
  loadMessages()
}

async function readMessage(message) {
  if (message.isRead === 1) return
  await request.put(`/message/read/${message.id}`)
  message.isRead = 1
}

async function readAll() {
  const unreadList = messages.value.filter((m) => m.isRead === 0)
  for (const m of unreadList) {
    await request.put(`/message/read/${m.id}`)
    m.isRead = 1
  }
}

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  closeSocket()
  messages.value = []
  router.push('/login')
}

watch(
  () => route.name,
  (name) => {
    if (name && name !== 'login') {
      connectSocket()
      loadMessages()
    }
  },
  { immediate: true }
)

function onSocketMessage() {
  loadMessages()
}

onMounted(() => {
  window.addEventListener('socket-message', onSocketMessage)
})

onBeforeUnmount(() => {
  window.removeEventListener('socket-message', onSocketMessage)
  closeSocket()
})
</script>

<template>
  <router-view v-if="isLogin" />
  <el-container v-else class="layout">
    <el-header class="header">
      <div class="title">校园二手 · 卖家后台</div>
      <div class="actions">
        <el-badge :value="unread" :hidden="unread === 0" class="badge">
          <el-button text @click="openMessages">
            <el-icon><Bell /></el-icon> 消息中心
          </el-button>
        </el-badge>
        <el-button text @click="logout">退出登录</el-button>
      </div>
    </el-header>
    <el-container>
      <el-aside width="180px" class="aside">
        <el-menu :default-active="$route.path" router>
          <el-menu-item index="/products">
            <el-icon><Goods /></el-icon>
            <span>商品管理</span>
          </el-menu-item>
          <el-menu-item index="/orders">
            <el-icon><List /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main>
        <router-view />
      </el-main>
    </el-container>

    <el-drawer v-model="drawerVisible" title="消息中心" size="400px">
      <div class="drawer-toolbar">
        <span class="drawer-tip">共 {{ messages.length }} 条，未读 {{ unread }} 条</span>
        <el-button link type="primary" :disabled="unread === 0" @click="readAll">全部标为已读</el-button>
      </div>
      <el-empty v-if="!messages.length" description="暂无消息" />
      <div
        v-for="m in messages"
        :key="m.id"
        class="msg-item"
        :class="{ unread: m.isRead === 0 }"
        @click="readMessage(m)"
      >
        <div class="msg-head">
          <el-tag size="small" :type="m.type === 'new_order' ? 'success' : 'info'">
            {{ typeLabel[m.type] || m.type }}
          </el-tag>
          <span class="msg-time">{{ m.createdAt }}</span>
        </div>
        <div class="msg-content">{{ m.content }}（订单 #{{ m.orderId }}）</div>
        <div class="msg-state">{{ m.isRead === 0 ? '未读，点击标为已读' : '已读' }}</div>
      </div>
    </el-drawer>
  </el-container>
</template>

<style scoped>
.layout { height: 100vh; }
.header { display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #e4e7ed; background: #fff; }
.title { font-weight: 700; font-size: 18px; }
.actions { display: flex; align-items: center; gap: 8px; }
.aside { border-right: 1px solid #e4e7ed; }
.drawer-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.drawer-tip { color: #909399; font-size: 13px; }
.msg-item { padding: 10px 12px; margin-bottom: 8px; border: 1px solid #ebeef5; border-radius: 8px; cursor: pointer; }
.msg-item.unread { background: #f0f9eb; border-color: #c2e7b0; }
.msg-head { display: flex; justify-content: space-between; align-items: center; }
.msg-time { color: #909399; font-size: 12px; }
.msg-content { margin: 8px 0 4px; font-size: 14px; }
.msg-state { color: #909399; font-size: 12px; }
.msg-item.unread .msg-state { color: #67c23a; }
</style>