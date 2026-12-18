import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/products' },
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  { path: '/products', name: 'products', component: () => import('../views/ProductManage.vue') },
  { path: '/orders', name: 'orders', component: () => import('../views/OrderManage.vue') }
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
