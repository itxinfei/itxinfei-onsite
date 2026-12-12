import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/index.vue'),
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
          meta: { title: '经营看板', permCode: 'menu:dashboard' },
        },
        // ---- 订单管理 ----
        {
          path: 'order/list',
          name: 'order-list',
          component: () => import('@/views/order/list.vue'),
          meta: { title: '订单监控', permCode: 'order:list' },
        },
        {
          path: 'order/:orderNo',
          name: 'order-detail',
          component: () => import('@/views/order/detail.vue'),
          // 详情页复用列表码（ADP 口径：详情不单独设码）
          meta: { title: '订单详情', permCode: 'order:list' },
        },
        {
          path: 'refund/list',
          name: 'refund-list',
          component: () => import('@/views/refund/list.vue'),
          meta: { title: '退款审核', permCode: 'order:list' },
        },
        {
          path: 'dispatch',
          name: 'dispatch',
          component: () => import('@/views/dispatch/index.vue'),
          meta: { title: '强制派单', permCode: 'order:dispatch' },
        },
        // ---- 财务管理 ----
        {
          path: 'finance/payments',
          name: 'finance-payments',
          component: () => import('@/views/finance/payments.vue'),
          meta: { title: '支付流水', permCode: 'finance:split' },
        },
        {
          path: 'finance/splits',
          name: 'finance-splits',
          component: () => import('@/views/finance/splits.vue'),
          meta: { title: '分账记录', permCode: 'finance:split' },
        },
        {
          path: 'finance/settlements',
          name: 'finance-settlements',
          component: () => import('@/views/finance/settlements.vue'),
          meta: { title: '结算单', permCode: 'finance:reconcile' },
        },
        {
          path: 'finance/platform-income',
          name: 'finance-platform-income',
          component: () => import('@/views/finance/platform-income.vue'),
          meta: { title: '平台收入', permCode: 'finance:tier-rule' },
        },
        // ---- 营销管理 ----
        {
          path: 'coupon/list',
          name: 'coupon-list',
          component: () => import('@/views/coupon/list.vue'),
          meta: { title: '优惠券模板', permCode: 'marketing:coupon' },
        },
        {
          path: 'activity/list',
          name: 'activity-list',
          component: () => import('@/views/activity/list.vue'),
          meta: { title: '营销活动', permCode: 'marketing:activity' },
        },
        // ---- 内容审核 ----
        {
          path: 'review/list',
          name: 'review-list',
          component: () => import('@/views/review/list.vue'),
          meta: { title: '评价管理', permCode: 'content:review' },
        },
        {
          path: 'complaint/list',
          name: 'complaint-list',
          component: () => import('@/views/complaint/list.vue'),
          meta: { title: '投诉处理', permCode: 'content:audit' },
        },
        // ---- 客服工单 ----
        {
          path: 'ticket/list',
          name: 'ticket-list',
          component: () => import('@/views/ticket/list.vue'),
          meta: { title: '工单列表', permCode: 'cs:ticket' },
        },
        {
          path: 'ticket/:ticketNo',
          name: 'ticket-detail',
          component: () => import('@/views/ticket/detail.vue'),
          meta: { title: '工单详情', permCode: 'cs:ticket' },
        },
        {
          path: 'alert',
          name: 'alert',
          component: () => import('@/views/alert/index.vue'),
          meta: { title: '预警中心', permCode: 'cs:sos-handle' },
        },
        // ---- 入驻审核 ----
        {
          path: 'audit',
          name: 'admin-audit',
          component: () => import('@/views/audit/index.vue'),
          meta: { title: '入驻审核', permCode: 'merchant:audit' },
        },
        // ---- 系统管理 ----
        {
          path: 'user/list',
          name: 'admin-user',
          component: () => import('@/views/user/list.vue'),
          meta: { title: '用户管理', permCode: 'user:list' },
        },
        {
          path: 'sys/user',
          name: 'sys-user',
          component: () => import('@/views/sys/user.vue'),
          meta: { title: '运营账号', permCode: 'system:user' },
        },
        {
          path: 'sys/role',
          name: 'sys-role',
          component: () => import('@/views/sys/role.vue'),
          meta: { title: '角色权限', permCode: 'system:role' },
        },
        {
          path: 'sys/dict',
          name: 'sys-dict',
          component: () => import('@/views/sys/dict.vue'),
          meta: { title: '字典管理', permCode: 'system:dict' },
        },
        {
          path: 'sys/audit-log',
          name: 'sys-audit-log',
          component: () => import('@/views/sys/audit-log.vue'),
          meta: { title: '审计日志', permCode: 'system:audit-log' },
        },
      ],
    },
    {
      // 无权限兜底页（顶层，不进 Layout；守卫拦截后落地）
      path: '/403',
      name: 'forbidden',
      component: () => import('@/views/error/forbidden.vue'),
    },
  ],
})

export default router