import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  { path: '/login', component: () => import('../views/LoginView.vue'), meta: { public: true } },
  { path: '/register', component: () => import('../views/RegisterView.vue'), meta: { public: true } },
  { path: '/', redirect: '/dashboard' },
  { path: '/dashboard', component: () => import('../views/DashboardView.vue') },
  { path: '/plans', component: () => import('../views/PlanView.vue') },
  { path: '/wrongs', component: () => import('../views/WrongView.vue') },
  { path: '/recommend', component: () => import('../views/RecommendView.vue') },
  { path: '/ai-analysis', component: () => import('../views/AiAnalysisView.vue') },
  { path: '/statistics', component: () => import('../views/StatisticsView.vue') },
  { path: '/:pathMatch(.*)*', component: () => import('../views/NotFoundView.vue'), meta: { public: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const userStore = useUserStore()
  const authenticated = userStore.token && !userStore.isTokenExpired()

  if (authenticated && (to.path === '/login' || to.path === '/register')) {
    return '/dashboard'
  }

  if (to.meta.public) return true

  if (!authenticated) {
    userStore.logout()
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  return true
})

export default router