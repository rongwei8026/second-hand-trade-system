<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api/request'
import { connectSocket } from '../utils/socket'

const router = useRouter()
const formRef = ref()
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  await formRef.value.validate()
  const data = await request.post('/user/login', form)
  if (data.role !== 'seller') {
    ElMessage.error('请使用卖家账号登录')
    return
  }
  localStorage.setItem('token', data.token)
  localStorage.setItem('user', JSON.stringify(data))
  connectSocket()
  router.push('/products')
}
</script>

<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <h2>卖家后台登录</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="onSubmit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" class="full" @click="onSubmit">登录</el-button>
      </el-form>
      <p class="tip">演示账号：seller / 123456</p>
    </el-card>
  </div>
</template>

<style scoped>
.login-wrap { height: 100vh; display: flex; align-items: center; justify-content: center; background: #f5f7fa; }
.login-card { width: 380px; padding: 12px; }
.login-card h2 { text-align: center; margin: 8px 0 20px; }
.full { width: 100%; }
.tip { text-align: center; color: #909399; font-size: 13px; }
</style>
