<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../api/request'

const orders = ref([])
const loading = ref(false)
const statusMap = { 0: '待发货', 1: '已发货', 2: '已完成', 3: '已取消' }
const tagType = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }

async function load() {
  loading.value = true
  try {
    orders.value = await request.get('/order/seller/list')
  } finally {
    loading.value = false
  }
}

async function ship(row) {
  try {
    await ElMessageBox.confirm(`确认给订单 ${row.orderNo} 发货吗？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await request.put(`/order/ship/${row.id}`)
  ElMessage.success('已标记发货，买家会收到通知')
  load()
}

function onSocketMessage() {
  load()
}

onMounted(() => {
  load()
  window.addEventListener('socket-message', onSocketMessage)
})

onBeforeUnmount(() => {
  window.removeEventListener('socket-message', onSocketMessage)
})
</script>

<template>
  <div>
    <el-table :data="orders" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="orderNo" label="订单号" min-width="170" />
      <el-table-column label="商品明细" min-width="230">
        <template #default="{ row }">
          <div v-for="it in row.items" :key="it.id" class="item-line">
            {{ it.productTitle }} × {{ it.quantity }}（￥{{ it.price }}）
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="buyerId" label="买家ID" width="90" />
      <el-table-column prop="totalAmount" label="金额" width="110" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="tagType[row.status]">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="下单时间" min-width="170" />
      <el-table-column label="操作" width="130" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" link type="primary" @click="ship(row)">
            <el-icon><Promotion /></el-icon> 标记发货
          </el-button>
          <span v-else class="done">—</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<style scoped>
.item-line { line-height: 1.7; }
.done { color: #c0c4cc; }
</style>