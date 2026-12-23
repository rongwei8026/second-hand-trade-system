<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import request from '../api/request'

const route = useRoute()
const router = useRouter()
const product = ref({})
const quantity = ref(1)

async function load() {
  product.value = await request.get(`/product/detail/${route.params.id}`)
}

async function buy() {
  try {
    await showConfirmDialog({
      title: '确认下单',
      message: `购买 ${quantity.value} 件，共 ￥${(product.value.price * quantity.value).toFixed(2)}`
    })
    await request.post('/order/create', {
      productId: product.value.id,
      quantity: quantity.value
    })
    showToast('下单成功')
    router.push('/orders')
  } catch (e) {
    // 用户取消或下单失败，不继续跳转
  }
}

onMounted(load)
</script>

<template>
  <div>
    <van-nav-bar title="商品详情" left-arrow @click-left="router.back()" fixed placeholder />
    <div class="hero">{{ product.title?.slice(0, 1) }}</div>
    <div class="content">
      <div class="title">{{ product.title }}</div>
      <div class="price">￥{{ product.price }}</div>
      <div class="desc">{{ product.description || '暂无描述' }}</div>
      <div class="stock">库存：{{ product.stock }} 件</div>
    </div>
    <div class="buy-bar">
      <van-stepper v-model="quantity" min="1" :max="product.stock || 1" />
      <van-button type="danger" round :disabled="!product.stock" @click="buy">
        {{ product.stock ? '立即购买' : '已售罄' }}
      </van-button>
    </div>
  </div>
</template>

<style scoped>
.hero { height: 200px; background: #ebedf0; display: flex; align-items: center; justify-content: center; font-size: 48px; color: #969799; }
.content { padding: 16px; }
.title { font-size: 20px; font-weight: 700; }
.price { color: #ee0a24; font-size: 24px; font-weight: 700; margin: 12px 0; }
.desc { color: #646566; line-height: 1.6; }
.stock { color: #969799; margin-top: 12px; }
.buy-bar { position: fixed; left: 0; right: 0; bottom: 0; display: flex; justify-content: space-between; align-items: center; padding: 12px 16px; background: #fff; box-shadow: 0 -2px 8px rgba(0,0,0,.05); }
</style>
