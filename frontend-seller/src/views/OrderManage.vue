<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../api/request'

const orders = ref([])
const loading = ref(false)
const statusMap = { 0: '待发货', 1: '已发货', 2: '已完成', 3: '已取消' }

async function load() {
  loading.value = true
  orders.value = await request.get('/order/seller/list')
  loading.value = false
}

async function ship(row) {
  await ElMessageBox.confirm(`确认给订单 ${row.orderNo} 发货吗？`, '提示', { type: 'warning' })
  await request.put(`/order/ship/${row.id}`)
  ElMessage.success('已标记发货，买家会收到通知')
  load()
}

onMounted(load)
</script>

<template>
  <el-table :data="orders" v-loading="loading" border stripe>
    <el-table-column prop="orderNo" label="订单号" min-width="180" />
    <el-table-column prop="totalAmount" label="金额" width="110" />
    <el-table-column label="状态" width="110">
      <template #default="{ row }">
        <el-tag :type="row.status === 0 ? 'warning' : 'success'">{{ statusMap[row.status] }}</el-tag>
      </template>
    </el-table-column>
    <el-table-column prop="createdAt" label="下单时间" min-width="170" />
    <el-table-column label="操作" width="140" fixed="right">
      <template #default="{ row }">
        <el-button v-if="row.status === 0" link type="primary" @click="ship(row)">
          <el-icon><Promotion /></el-icon> 标记发货
        </el-button>
      </template>
    </el-table-column>
  </el-table>
</template>
