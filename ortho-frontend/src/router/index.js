import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    children: [
      { path: '', redirect: '/home' },
      { path: 'home', component: () => import('../views/Home.vue'), meta: { title: '首页', roles: ['patient', 'doctor', 'admin'] } },
      { path: 'plans', component: () => import('../views/Plans.vue'), meta: { title: '康复计划', roles: ['patient', 'doctor'] } },
      { path: 'records', component: () => import('../views/Records.vue'), meta: { title: '打卡记录', roles: ['patient', 'doctor'] } },
      { path: 'messages', component: () => import('../views/Messages.vue'), meta: { title: '留言咨询', roles: ['patient', 'doctor'] } },
      { path: 'patients', component: () => import('../views/Patients.vue'), meta: { title: '患者管理', roles: ['doctor'] } },
      { path: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '统计看板', roles: ['doctor'] } },
      { path: 'users', component: () => import('../views/Users.vue'), meta: { title: '系统管理', roles: ['admin'] } },
    ],
  },
  { path: '/:pathMatch(.*)*', redirect: '/home' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫：未登录跳登录页；角色不匹配回首页
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) return '/login'
  if (to.path === '/login' && token) return '/'
  const role = localStorage.getItem('role') || ''
  if (to.meta.roles && !to.meta.roles.includes(role)) return '/home'
})

export default router
