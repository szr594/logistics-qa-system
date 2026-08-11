import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/', name: 'Home', component: () => import('../views/Home.vue'), meta: { requiresAuth: true } },
  { path: '/waybill', name: 'WaybillManage', component: () => import('../views/WaybillManage.vue'), meta: { requiresAuth: true } },
  { path: '/cargo', name: 'CargoManage', component: () => import('../views/CargoManage.vue'), meta: { requiresAuth: true } },
  { path: '/chat', name: 'ChatAssistant', component: () => import('../views/ChatAssistant.vue'), meta: { requiresAuth: true } },
  { path: '/knowledge', name: 'KnowledgeBase', component: () => import('../views/KnowledgeBase.vue'), meta: { requiresAuth: true } },
  { path: '/', redirect: '/waybill' },
]

const router = createRouter({ history: createWebHistory(), routes })

function authGuard(to, from, next) {
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && userStore.isLoggedIn) {
    next('/waybill')
  } else {
    next()
  }
}

router.beforeEach(authGuard)

export default router
