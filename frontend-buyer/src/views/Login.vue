<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import request from '../api/request'
import { connectSocket } from '../utils/socket'

const router = useRouter()
const mode = ref('login')
const form = reactive({ username: '', password: '', nickname: '', confirmPassword: '' })

function switchMode(next) {
  mode.value = next
  form.password = ''
  form.confirmPassword = ''
}

async function onSubmit() {
  if (!form.username || !form.password) {
    showToast('请输入用户名和密码')
    return
  }
  if (mode.value === 'register') {
    if (form.password.length < 6) {
      showToast('密码至少 6 位')
      return
    }
    if (form.password !== form.confirmPassword) {
      showToast('两次输入的密码不一致')
      return
    }
    await request.post('/user/register', {
      username: form.username,
      password: form.password,
      nickname: form.nickname,
      role: 'buyer'
    })
    showToast('注册成功，请登录')
    mode.value = 'login'
    form.password = ''
    form.confirmPassword = ''
    return
  }
  const data = await request.post('/user/login', form)
  localStorage.setItem('token', data.token)
  localStorage.setItem('user', JSON.stringify(data))
  window.dispatchEvent(new Event('socket-connect'))
  showToast('登录成功')
  router.push('/')
}
</script>

<template>
  <div class="login-page">
    <div class="brand">
      <h1>校园二手</h1>
      <p>买家端</p>
    </div>
    <div class="switch">
      <span :class="{ active: mode === 'login' }" @click="switchMode('login')">登录</span>
      <span :class="{ active: mode === 'register' }" @click="switchMode('register')">注册买家</span>
    </div>
    <van-form @submit="onSubmit">
      <van-cell-group inset>
        <van-field v-model="form.username" name="username" label="用户名" placeholder="请输入用户名" clearable />
        <van-field
          v-if="mode === 'register'"
          v-model="form.nickname"
          name="nickname"
          label="昵称"
          placeholder="选填，不填则使用用户名"
          clearable
        />
        <van-field v-model="form.password" type="password" name="password" label="密码" placeholder="请输入密码" clearable />
        <van-field
          v-if="mode === 'register'"
          v-model="form.confirmPassword"
          type="password"
          name="confirmPassword"
          label="确认密码"
          placeholder="请再次输入密码"
          clearable
        />
      </van-cell-group>
      <div class="submit">
        <van-button round block type="primary" native-type="submit">
          {{ mode === 'login' ? '登录' : '注册并返回登录' }}
        </van-button>
      </div>
    </van-form>
    <p class="tip">演示账号：buyer / 123456</p>
  </div>
</template>

<style scoped>
.login-page { padding: 32px 16px; }
.brand { text-align: center; margin: 32px 0 24px; }
.brand h1 { font-size: 28px; margin: 0; }
.brand p { color: #969799; margin: 8px 0 0; }
.switch { display: flex; justify-content: center; gap: 32px; margin-bottom: 16px; font-size: 16px; color: #646566; }
.switch span { padding-bottom: 6px; cursor: pointer; }
.switch .active { color: #1989fa; font-weight: 600; border-bottom: 2px solid #1989fa; }
.submit { margin: 24px 16px; }
.tip { text-align: center; color: #969799; font-size: 13px; }
</style>