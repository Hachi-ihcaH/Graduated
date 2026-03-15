import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../api/auth'

const routes = [
  { path: '/', name: 'Public', component: () => import('../views/Public/index.vue'), meta: { public: true } },
  { path: '/login', name: 'Login', component: () => import('../views/Login/index.vue'), meta: { public: true } },
  { path: '/student', name: 'Student', component: () => import('../views/Student/index.vue'), meta: { role: 'ROLE_STUDENT' } },
  { path: '/admin', name: 'Admin', component: () => import('../views/Admin/index.vue'), meta: { role: 'ROLE_ADMIN' } },
  { path: '/profile', redirect: { path: '/admin', query: { tab: 'profile' } } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = getToken()
  const role = token ? (localStorage.getItem('role') || '') : ''
  if (to.meta.public) {
    next()
    return
  }
  if (!token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  if (to.meta.auth) {
    next()
    return
  }
  if (to.meta.role && to.meta.role !== role) {
    if (role === 'ROLE_ADMIN') next({ path: '/admin' })
    else if (role === 'ROLE_STUDENT') next({ path: '/student' })
    else next({ path: '/login' })
    return
  }
  next()
})

export default router
