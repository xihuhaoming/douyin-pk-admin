import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { public: true, title: '登录' },
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '运营概览' },
      },
      {
        path: 'matches',
        name: 'Matches',
        component: () => import('@/views/matches/index.vue'),
        meta: { title: '对局数据' },
      },
      {
        path: 'matches/:matchId',
        name: 'MatchDetail',
        component: () => import('@/views/matches/detail.vue'),
        meta: { title: '对局详情' },
      },
      {
        path: 'viewers',
        name: 'Viewers',
        component: () => import('@/views/viewers/index.vue'),
        meta: { title: '观众数据' },
      },
      {
        path: 'viewers/:openid',
        name: 'ViewerDetail',
        component: () => import('@/views/viewers/detail.vue'),
        meta: { title: '观众详情' },
      },
      {
        path: 'points',
        name: 'Points',
        component: () => import('@/views/points/index.vue'),
        meta: { title: '积分补发' },
      },
      {
        path: 'leaderboard',
        name: 'Leaderboard',
        component: () => import('@/views/leaderboard/index.vue'),
        meta: { title: '周月榜' },
      },
      {
        path: 'gifts',
        name: 'Gifts',
        component: () => import('@/views/gifts/index.vue'),
        meta: { title: '礼物补录' },
      },
      {
        path: 'operations',
        name: 'Operations',
        component: () => import('@/views/operations/index.vue'),
        meta: { title: '操作日志' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { public: true, title: '页面不存在' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.public) {
    if (to.path === '/login' && auth.isLoggedIn) return '/'
    return true
  }
  if (!auth.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

router.afterEach((to) => {
  document.title = `${to.meta.title || '运营后台'} · 古墓夺宝`
})

export default router
