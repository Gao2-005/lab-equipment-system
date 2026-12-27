import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/devices',
    children: [
      { path: 'devices', name: 'devices', component: () => import('../views/DeviceList.vue') },
      { path: 'reservations', name: 'reservations', component: () => import('../views/ReservationList.vue') },
      { path: 'approvals', name: 'approvals', component: () => import('../views/ApprovalList.vue') },
      { path: 'usages', name: 'usages', component: () => import('../views/UsageList.vue') },
      { path: 'repairs', name: 'repairs', component: () => import('../views/RepairList.vue') },
      { path: 'repair-manage', name: 'repairManage', component: () => import('../views/RepairManage.vue') },
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'realtime', name: 'realtime', component: () => import('../views/RealtimeDashboard.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.path !== '/login' && !auth.token) {
    return '/login'
  }
  if (to.path === '/login' && auth.token) {
    return '/'
  }
})

export default router

