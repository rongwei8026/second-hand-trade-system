import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/Home.vue') },
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  { path: '/product/:id', name: 'detail', component: () => import('../views/ProductDetail.vue') },
  { path: '/orders', name: 'orders', component: () => import('../views/MyOrders.vue') }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

router.beforeEach((to) => {
  if (to.name !== 'login' && !localStorage.getItem('token')) {
    return { name: 'login' }
  }
  return true
})

export default router
