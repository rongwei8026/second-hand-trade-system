<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import request from '../api/request'
import { connectSocket } from '../utils/socket'

const router = useRouter()
const form = reactive({ username: '', password: '' })

async function onSubmit() {
  if (!form.username || !form.password) {
    showToast('请输入用户名和密码')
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
      <p>买家端登录</p>
    </div>
    <van-form @submit="onSubmit">
      <van-cell-group inset>
        <van-field v-model="form.username" name="username" label="用户名" placeholder="请输入用户名" clearable />
        <van-field v-model="form.password" type="password" name="password" label="密码" placeholder="请输入密码" clearable />
      </van-cell-group>
      <div class="submit">
        <van-button round block type="primary" native-type="submit">登录</van-button>
      </div>
    </van-form>
    <p class="tip">演示账号：buyer / 123456</p>
  </div>
</template>

<style scoped>
.login-page { padding: 32px 16px; }
.brand { text-align: center; margin: 40px 0 32px; }
.brand h1 { font-size: 28px; margin: 0; }
.brand p { color: #969799; margin: 8px 0 0; }
.submit { margin: 24px 16px; }
.tip { text-align: center; color: #969799; font-size: 13px; }
</style>
