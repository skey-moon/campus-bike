import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  { path: '/', component: () => import('@/pages/Home.vue') },
  { path: '/login', component: () => import('@/pages/Login.vue') },
  { path: '/register', component: () => import('@/pages/Register.vue') },
  { path: '/debug', component: () => import('@/pages/TestDebug.vue') },
  { path: '/user-dashboard', component: () => import('@/pages/UserDashboard.vue') },
  { path: '/admin-dashboard', component: () => import('@/pages/AdminDashboard.vue') },
  { path: '/bike-map', component: () => import('@/pages/BikeMap.vue') },
  { path: '/bike-list', component: () => import('@/pages/BikeList.vue') },
  { path: '/geofences', component: () => import('@/pages/GeofenceManagement.vue') },
  { path: '/riding', component: () => import('@/pages/RidingStatus.vue') },
  { path: '/order-list', component: () => import('@/pages/OrderList.vue') },
  { path: '/maintenance-list', component: () => import('@/pages/MaintenanceList.vue') },
  { path: '/profile', component: () => import('@/pages/Profile.vue') },
  { path: '/payment/:orderId', component: () => import('@/pages/PaymentPage.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  auth.hydrate()

  const needsAuth = ['/user-dashboard', '/admin-dashboard', '/bike-map', '/bike-list', '/geofences', '/riding', '/order-list', '/maintenance-list', '/profile', '/payment'].some(
    (p) => to.path === p || to.path.startsWith(p + '/')
  )

  if (!needsAuth) return true
  if (!auth.isAuthenticated) return '/login'

  if (to.path.startsWith('/admin-dashboard') && auth.currentUser?.role !== 'admin') return '/login'
  if (to.path.startsWith('/bike-map') && auth.currentUser?.role !== 'admin') return '/login'
  if (to.path.startsWith('/geofences') && auth.currentUser?.role !== 'admin') return '/login'
  return true
})

export default router
