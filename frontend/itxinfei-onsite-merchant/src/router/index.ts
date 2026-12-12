import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/index.vue'),
      meta: { title: '登录', public: true },
    },
    {
      path: '/',
      component: Layout,
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'dashboard',
          component: () => import('@/views/dashboard/index.vue'),
          meta: { title: 'Dashboard', icon: 'DataAnalysis' },
        },
        {
          path: 'order/list',
          name: 'order-list',
          component: () => import('@/views/order/list.vue'),
          meta: { title: '订单管理', icon: 'List' },
        },
        {
          path: 'order/detail/:orderNo',
          name: 'order-detail',
          component: () => import('@/views/order/detail.vue'),
          meta: { title: '订单详情', hidden: true },
        },
        {
          path: 'therapist/list',
          name: 'therapist-list',
          component: () => import('@/views/therapist/list.vue'),
          meta: { title: '技师管理', icon: 'User' },
        },
        {
          // 待接单池（08 §4.4 GET /pending）：39 §2.6「待处理事项 · 直达派单」落点，
          // 不作一级菜单，由 Dashboard 待处理区跳转
          path: 'dispatch/pending',
          name: 'dispatch-pending',
          component: () => import('@/views/dispatch/pending.vue'),
          meta: { title: '待接单池', hidden: true },
        },
        {
          path: 'service/list',
          name: 'service-list',
          component: () => import('@/views/service/list.vue'),
          meta: { title: '服务管理', icon: 'Goods' },
        },
        {
          path: 'finance',
          name: 'finance',
          component: () => import('@/views/finance/index.vue'),
          meta: { title: '财务对账', icon: 'Wallet' },
        },
        {
          path: 'staff/list',
          name: 'staff-list',
          component: () => import('@/views/staff/list.vue'),
          meta: { title: '子账号', icon: 'UserFilled' },
        },
        {
          path: 'setting/info',
          name: 'setting-info',
          component: () => import('@/views/setting/info.vue'),
          meta: { title: '设置', icon: 'Setting' },
        },
      ],
    },
  ],
})

export default router
