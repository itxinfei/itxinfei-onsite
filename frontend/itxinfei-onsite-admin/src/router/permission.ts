// admin 侧边栏菜单树 + 路由权限码映射（单一来源）
// 权限码唯一来源：docs/14-初始化数据.sql §7 sys_permission（v1.17，70 码）；
// 本文件只做「路由/菜单 ↔ 已注册权限码」的映射，不发明新码（AGENTS §3.1）。
// 口径：菜单显隐由 perm_code 驱动，path 仅作路由参考（若依 RuoYi / Ant Design Pro 通行做法）。

export interface MenuNode {
  key: string
  title: string
  /** 可跳转路由；父组无 path */
  path?: string
  /** 14.sql 已注册权限码 */
  permCode?: string
  children?: MenuNode[]
}

/** 侧边栏菜单树（与 layout/index.vue 渲染一一对应） */
export const ADMIN_MENUS: MenuNode[] = [
  { key: 'dashboard', title: '经营看板', path: '/dashboard', permCode: 'menu:dashboard' },
  {
    key: 'order',
    title: '订单管理',
    permCode: 'menu:order',
    children: [
      { key: 'order-list', title: '订单监控', path: '/order/list', permCode: 'order:list' },
      // 退款审核复用 order:list（详情/列表同模块，ADP 口径不单独设码）
      { key: 'refund-list', title: '退款审核', path: '/refund/list', permCode: 'order:list' },
      { key: 'dispatch', title: '强制派单', path: '/dispatch', permCode: 'order:dispatch' },
    ],
  },
  {
    key: 'finance',
    title: '财务管理',
    permCode: 'menu:finance',
    children: [
      { key: 'finance-payments', title: '支付流水', path: '/finance/payments', permCode: 'finance:split' },
      { key: 'finance-splits', title: '分账记录', path: '/finance/splits', permCode: 'finance:split' },
      { key: 'finance-settlements', title: '结算单', path: '/finance/settlements', permCode: 'finance:reconcile' },
      { key: 'finance-platform-income', title: '平台收入', path: '/finance/platform-income', permCode: 'finance:tier-rule' },
    ],
  },
  {
    key: 'marketing',
    title: '营销管理',
    permCode: 'menu:marketing',
    children: [
      { key: 'coupon-list', title: '优惠券模板', path: '/coupon/list', permCode: 'marketing:coupon' },
      { key: 'activity-list', title: '营销活动', path: '/activity/list', permCode: 'marketing:activity' },
    ],
  },
  {
    key: 'content',
    title: '内容审核',
    permCode: 'menu:content',
    children: [
      { key: 'review-list', title: '评价管理', path: '/review/list', permCode: 'content:review' },
      { key: 'complaint-list', title: '投诉处理', path: '/complaint/list', permCode: 'content:audit' },
    ],
  },
  {
    key: 'cs',
    title: '客服工单',
    permCode: 'menu:cs',
    children: [
      { key: 'ticket-list', title: '工单列表', path: '/ticket/list', permCode: 'cs:ticket' },
      { key: 'alert', title: '预警中心', path: '/alert', permCode: 'cs:sos-handle' },
    ],
  },
  {
    key: 'sys',
    title: '系统管理',
    permCode: 'menu:system',
    children: [
      { key: 'audit', title: '入驻审核', path: '/audit', permCode: 'merchant:audit' },
      { key: 'admin-user', title: '用户管理', path: '/user/list', permCode: 'user:list' },
      { key: 'sys-user', title: '运营账号', path: '/sys/user', permCode: 'system:user' },
      { key: 'sys-role', title: '角色权限', path: '/sys/role', permCode: 'system:role' },
      { key: 'sys-dict', title: '字典管理', path: '/sys/dict', permCode: 'system:dict' },
      { key: 'sys-audit-log', title: '审计日志', path: '/sys/audit-log', permCode: 'system:audit-log' },
    ],
  },
]

/** 按权限码过滤菜单树：无 permCode 或不持有该码者剔除；子项全空则剔除父组 */
export function filterMenus(nodes: MenuNode[], has: (code: string) => boolean): MenuNode[] {
  const result: MenuNode[] = []
  for (const node of nodes) {
    if (node.permCode && !has(node.permCode)) continue
    const children = node.children ? filterMenus(node.children, has) : undefined
    if (children && children.length === 0) continue
    result.push(children ? { ...node, children } : { ...node })
  }
  return result
}

/** 路由 path → 权限码（路由 meta.permCode 的对照表，供守卫与文档对账） */
export const ROUTE_PERM_CODES: Record<string, string> = {
  '/dashboard': 'menu:dashboard',
  '/order/list': 'order:list',
  '/refund/list': 'order:list',
  '/dispatch': 'order:dispatch',
  '/finance/payments': 'finance:split',
  '/finance/splits': 'finance:split',
  '/finance/settlements': 'finance:reconcile',
  '/finance/platform-income': 'finance:tier-rule',
  '/coupon/list': 'marketing:coupon',
  '/activity/list': 'marketing:activity',
  '/review/list': 'content:review',
  '/complaint/list': 'content:audit',
  '/ticket/list': 'cs:ticket',
  '/alert': 'cs:sos-handle',
  '/audit': 'merchant:audit',
  '/user/list': 'user:list',
  '/sys/user': 'system:user',
  '/sys/role': 'system:role',
  '/sys/dict': 'system:dict',
  '/sys/audit-log': 'system:audit-log',
}
