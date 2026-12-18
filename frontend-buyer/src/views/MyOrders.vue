<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '../api/request'

const router = useRouter()
const orders = ref([])
const statusMap = { 0: '待发货', 1: '已发货', 2: '已完成', 3: '已取消' }

async function load() {
  orders.value = await request.get('/order/buyer/list')
}

onMounted(load)
</script>

<template>
  <div>
    <van-nav-bar title="我的订单" fixed placeholder />
    <van-empty v-if="!orders.length" description="暂无订单" />
    <van-cell v-for="o in orders" :key="o.id" class="order-card">
      <div class="row">
        <span>订单号：{{ o.orderNo }}</span>
        <span class="status">{{ statusMap[o.status] }}</span>
      </div>
      <div class="amount">￥{{ o.totalAmount }}</div>
      <div class="time">{{ o.createdAt }}</div>
    </van-cell>
    <van-tabbar route>
      <van-tabbar-item replace to="/" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item replace to="/orders" icon="orders-o">我的订单</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<style scoped>
.order-card { margin: 8px 12px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,.05); }
.row { display: flex; justify-content: space-between; }
.status { color: #ee0a24; }
.amount { color: #ee0a24; font-size: 18px; font-weight: 700; margin: 6px 0; }
.time { color: #969799; font-size: 12px; }
</style>
