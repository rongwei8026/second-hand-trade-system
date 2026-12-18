<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { connectSocket, closeSocket, onNotify, getNotifyCount, resetNotify } from './utils/socket'

const route = useRoute()
const router = useRouter()
const unread = ref(getNotifyCount())

const isLogin = computed(() => route.name === 'login')

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  closeSocket()
  router.push('/login')
}

onMounted(() => {
  connectSocket()
  onNotify((count) => {
    unread.value = count
  })
})

onBeforeUnmount(() => {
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
          <el-button text @click="resetNotify">新订单</el-button>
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
  </el-container>
</template>

<style scoped>
.layout { height: 100vh; }
.header { display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #e4e7ed; background: #fff; }
.title { font-weight: 700; font-size: 18px; }
.actions { display: flex; align-items: center; gap: 8px; }
.aside { border-right: 1px solid #e4e7ed; }
</style>
