<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '../api/request'

const router = useRouter()
const keyword = ref('')
const products = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  products.value = await request.get('/product/list', { params: { keyword: keyword.value } })
  loading.value = false
}

function goDetail(id) {
  router.push(`/product/${id}`)
}

onMounted(load)
</script>

<template>
  <div class="home">
    <van-nav-bar title="校园二手" fixed placeholder />
    <van-search v-model="keyword" placeholder="搜索商品" @search="load" />
    <van-pull-refresh v-model="loading" @refresh="load">
      <van-list :finished="true" finished-text="没有更多了">
        <van-cell v-for="p in products" :key="p.id" @click="goDetail(p.id)">
          <div class="product">
            <div class="cover">{{ p.title.slice(0, 1) }}</div>
            <div class="info">
              <div class="title">{{ p.title }}</div>
              <div class="desc">{{ p.description || '暂无描述' }}</div>
              <div class="bottom">
                <span class="price">￥{{ p.price }}</span>
                <span class="stock">库存 {{ p.stock }}</span>
              </div>
            </div>
          </div>
        </van-cell>
      </van-list>
    </van-pull-refresh>
    <van-tabbar route>
      <van-tabbar-item replace to="/" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item replace to="/orders" icon="orders-o">我的订单</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<style scoped>
.home { padding-bottom: 50px; }
.product { display: flex; gap: 12px; }
.cover { width: 64px; height: 64px; background: #ebedf0; border-radius: 8px; display: flex; align-items: center; justify-content: center; color: #646566; font-size: 24px; flex-shrink: 0; }
.info { flex: 1; min-width: 0; }
.title { font-weight: 600; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.desc { color: #969799; font-size: 13px; margin: 4px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.bottom { display: flex; justify-content: space-between; align-items: center; }
.price { color: #ee0a24; font-weight: 700; }
.stock { color: #969799; font-size: 12px; }
</style>
