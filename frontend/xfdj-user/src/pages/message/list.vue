<script lang="ts" setup>
// 消息中心：1:1 复刻 docs/prototypes/c-message.html
// 结构：浅绿页头（消息通知 + 清除未读 + 消息管理）+ 4 分类宫格 + 空态/分组列表 + toast
// 数据：优先 08 §2.9 通知接口（有数据用真实值），无数据回退原型示例（保持 1:1 观感）
import { computed, reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getNotificationList, readAllNotifications } from '@/api/notification'
import type { INotificationItem } from '@/api/notification'

defineOptions({ name: 'MessageList' })

definePage({
  style: {
    // 原型是自定义页头（.page-head--tall），无原生导航栏
    navigationStyle: 'custom',
  },
})

interface Msg {
  id: string
  type: 'order' | 'activity' | 'system' | 'ticket' | 'refund'
  title: string
  summary: string
  time: string
  group: '今天' | '昨天' | '更早'
  unread: boolean
}

/** 四个分类入口（真机 message.png：订单服务/活动通知/系统通知/在线客服） */
const CATS = [
  { key: 'order', label: '订单服务', icon: '/static/proto/icons/msg-cat-order-accent.svg' },
  { key: 'activity', label: '活动通知', icon: '/static/proto/icons/msg-cat-activity-accent.svg' },
  { key: 'system', label: '系统通知', icon: '/static/proto/icons/msg-cat-system-accent.svg' },
  { key: 'service', label: '在线客服', icon: '/static/proto/icons/msg-cat-service-accent.svg' },
] as const

type CatKey = (typeof CATS)[number]['key']

/** 订单服务含交易/售后三类（order/ticket/refund），保留 09 §6.2.7 五类数据口径 */
const CAT_TYPES: Record<CatKey, Msg['type'][]> = {
  order: ['order', 'ticket', 'refund'],
  activity: ['activity'],
  system: ['system'],
  service: [],
}

const TYPE_ICON: Record<Msg['type'], string> = {
  order: '/static/proto/icons/msg-type-order.svg',
  activity: '/static/proto/icons/msg-type-activity.svg',
  system: '/static/proto/icons/msg-type-system.svg',
  ticket: '/static/proto/icons/msg-type-ticket.svg',
  refund: '/static/proto/icons/msg-type-refund.svg',
}

/** 图标底色语义类（原型 .msg-card__icon--*） */
const TYPE_COLOR: Record<Msg['type'], string> = {
  order: 'green',
  activity: 'orange',
  system: 'teal',
  ticket: 'blue',
  refund: 'alert',
}

const GROUP_ORDER = ['今天', '昨天', '更早'] as const

/* ---- 08 通知 → 页面五类映射与时间分组 ---- */

/** 08 type（1售后 2系统 3活动 4工单 5退款）→ 页面消息类型 */
const NOTIFY_TYPE_MAP: Record<number, Msg['type']> = {
  1: 'order',
  2: 'system',
  3: 'activity',
  4: 'ticket',
  5: 'refund',
}

/** 距今天数（按本地日期对齐，08 时间口径 Asia/Shanghai） */
function dayDiff(iso: string): number {
  const d = new Date(iso)
  if (Number.isNaN(d.getTime()))
    return 999
  const now = new Date()
  const a = new Date(d.getFullYear(), d.getMonth(), d.getDate()).getTime()
  const b = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime()
  return Math.round((b - a) / 86400000)
}

function groupOf(iso: string): Msg['group'] {
  const diff = dayDiff(iso)
  if (diff <= 0)
    return '今天'
  if (diff === 1)
    return '昨天'
  return '更早'
}

function formatNotifyTime(iso: string): string {
  const diff = dayDiff(iso)
  const hm = iso.length >= 16 ? iso.slice(11, 16) : ''
  if (diff <= 0)
    return `今天 ${hm}`.trim()
  if (diff === 1)
    return `昨天 ${hm}`.trim()
  return diff > 900 ? iso.slice(0, 10) : `${diff} 天前`
}

function toMsg(n: INotificationItem): Msg {
  return {
    id: n.id,
    type: NOTIFY_TYPE_MAP[n.type] || 'system',
    title: n.title,
    summary: n.body || '',
    time: formatNotifyTime(n.createdAt),
    group: groupOf(n.createdAt),
    unread: n.isRead === 0,
  }
}

/** 真实通知（有数据才启用，否则回退原型示例） */
const remote = ref<Msg[]>([])
const usingRemote = ref(false)

onLoad(async () => {
  try {
    const res = await getNotificationList({ pageNum: 1, pageSize: 50 })
    if (res.records?.length) {
      remote.value = res.records.map(toMsg)
      usingRemote.value = true
    }
  }
  catch (e) {
    console.error('加载消息通知失败:', e)
  }
})

/** 示例消息（口径 14-初始化数据.sql id120-124） */
const messages = reactive<Msg[]>([
  { id: 'o1', type: 'order', title: '服务完成，待您验收', summary: '技师已完成服务，请在 24h 内确认验收（G9 双确认）', time: '今天 16:12', group: '今天', unread: true },
  { id: 'o2', type: 'order', title: '技师已接单', summary: '技师张小芳已接单，预计 19:40 到达', time: '今天 14:05', group: '今天', unread: false },
  { id: 'a1', type: 'activity', title: '新人礼包已到账', summary: '¥40 现金券可使用，请在有效期内使用', time: '今天 10:20', group: '今天', unread: true },
  { id: 'a2', type: 'activity', title: '节假日大促', summary: '劳动节大促，全场推拿 8 折起', time: '昨天 09:12', group: '昨天', unread: false },
  { id: 's1', type: 'system', title: '实名认证通过', summary: '实名认证成功，您可进行下单了', time: '今天 09:30', group: '今天', unread: false },
  { id: 's2', type: 'system', title: '账号安全变更提醒', summary: '您的账号安全设置已变更，如非本人操作请立即联系客服', time: '昨天 20:46', group: '昨天', unread: true },
  { id: 't1', type: 'ticket', title: '工单已受理', summary: '您的工单 TK-01 已受理，正在取证处理', time: '今天 15:40', group: '今天', unread: true },
  { id: 't2', type: 'ticket', title: '工单进度更新', summary: '您的投诉工单已推进至取证阶段', time: '昨天 16:20', group: '昨天', unread: false },
  { id: 'r1', type: 'refund', title: '退款已到账', summary: '订单 XF26…018 退款 ¥168 已原路返回，请查收', time: '昨天 11:05', group: '昨天', unread: true },
  { id: 'r2', type: 'refund', title: '退款申请已提交', summary: '您的退款申请已提交，预计 2 小时内完成审核', time: '3 天前', group: '更早', unread: false },
])

/** null = 未选中任何分类 → 真机空态「暂无消息」 */
const activeCat = ref<CatKey | null>(null)

const source = computed(() => (usingRemote.value ? remote.value : messages))

const isEmpty = computed(() => {
  if (!activeCat.value)
    return true
  return !source.value.some(m => CAT_TYPES[activeCat.value!].includes(m.type))
})

const emptyText = computed(() => {
  if (!activeCat.value)
    return '暂无消息'
  const cat = CATS.find(c => c.key === activeCat.value)
  return `暂无${cat?.label ?? ''}消息`
})

const groups = computed(() => {
  if (!activeCat.value || isEmpty.value)
    return []
  const types = CAT_TYPES[activeCat.value]
  const items = source.value.filter(m => types.includes(m.type))
  return GROUP_ORDER
    .map(label => ({ label, items: items.filter(m => m.group === label) }))
    .filter(g => g.items.length > 0)
})

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

/** 分类宫格：再次点击取消选中 → 回到真机空态；在线客服为后续版本入口 */
function handleCat(key: CatKey) {
  if (key === 'service') {
    say('在线客服在后续版本开放')
    return
  }
  activeCat.value = activeCat.value === key ? null : key
}

function handleCard(m: Msg) {
  if (!m.unread)
    return
  m.unread = false
  say('已标记为已读')
}

/** 全部已读（08 §2.9 PUT notification/read-all） */
async function handleClear() {
  const n = source.value.filter(m => m.unread).length
  if (n === 0) {
    say('暂无未读消息可清除')
    return
  }
  if (usingRemote.value) {
    try {
      await readAllNotifications()
    }
    catch (e) {
      console.error('全部已读失败:', e)
    }
  }
  source.value.forEach((m) => {
    m.unread = false
  })
  say(`已清除 ${n} 条未读消息`)
}

function handleManage() {
  say('消息管理在后续版本开放')
}
</script>

<template>
  <view class="app app--column">
    <!-- 浅绿页头：标题 + 清除未读 + 消息管理 -->
    <app-page-head title="消息通知" modifier="page-head--tall" :back="false">
      <template #right>
        <view class="head-clear head-action" @click="handleClear" hover-class="press-hover" :hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/msg-clear-ink2.svg" mode="aspectFit" />
          <text class="head-action__text">清除未读</text>
        </view>
        <view class="head-manage" @click="handleManage" hover-class="press-hover" :hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/msg-manage-ink.svg" mode="aspectFit" />
          <text class="head-manage__text">消息管理</text>
        </view>
      </template>
    </app-page-head>

    <!-- 分类入口宫格 -->
    <view class="msg-cat-panel">
      <view class="quick-grid">
        <view
          v-for="c in CATS"
          :key="c.key"
          class="cat"
          :class="[`cat--${c.key}`, { 'cat--on': activeCat === c.key }]"
          @click="handleCat(c.key)"
          hover-class="press-hover"
          :hover-stay-time="80"
        >
          <view class="cat__disc">
            <image class="cat__icon" :src="c.icon" mode="aspectFit" />
          </view>
          <text class="cat__label">{{ c.label }}</text>
        </view>
      </view>
    </view>

    <!-- 主体：默认空态；点分类后展示分组消息列表 -->
    <view class="msg-area" :class="{ 'is-empty': isEmpty }">
      <view v-if="!isEmpty" class="msg-list">
        <template v-for="g in groups" :key="g.label">
          <text class="msg-group__label">{{ g.label }}</text>
          <view
            v-for="m in g.items"
            :key="m.id"
            class="msg-card"
            :class="{ 'is-read': !m.unread }"
            @click="handleCard(m)"
            hover-class="press-hover"
            :hover-stay-time="80"
          >
            <view class="msg-card__icon" :class="`msg-card__icon--${TYPE_COLOR[m.type]}`">
              <image class="msg-card__icon-img" :src="TYPE_ICON[m.type]" mode="aspectFit" />
            </view>
            <view class="msg-card__body">
              <text class="msg-card__title">{{ m.title }}</text>
              <text class="msg-card__summary">{{ m.summary }}</text>
              <text class="msg-card__time">{{ m.time }}</text>
            </view>
            <view v-if="m.unread" class="msg-card__dot" />
          </view>
        </template>
        <text class="msg-end">没有更多了</text>
      </view>

      <view v-else class="empty-state">
        <image class="icon" src="/static/proto/icons/msg-empty-rule.svg" mode="aspectFit" />
        <text class="empty-state__text">{{ emptyText }}</text>
      </view>
    </view>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-message.html <style>（.msg-cat-panel / .cat / .msg-area / .msg-* / .empty-state 例外见全局） */

/* 页头「消息管理」：图标+文字胶囊，区别于单图标的共享 .head-icon（34×34 grid 撑不下双节点）。
 * 外观对齐共享 .head-action 白卡 pill；::after 透明外扩把命中区补到 ≥44 高。 */
.head-manage {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  /* head-row 空间紧张时 flex item 默认会被压缩，文字竖排；禁止收缩并保持单行 */
  flex: none;
  white-space: nowrap;
  min-height: var(--control-h-sm);
  padding: 0 var(--space-sm);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-2);
  background: var(--color-paper);
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-card);

  .icon {
    width: var(--icon-md);
    height: var(--icon-md);
  }

  &__text {
    white-space: nowrap;
  }
}

.head-manage::after {
  content: '';
  position: absolute;
  inset: -5px 0;
  border-radius: inherit;
}

/* 分类入口宫格面板（白底圆角卡 + 1 行 4 列） */
.msg-cat-panel {
  padding: var(--space-md) var(--space-sm);
  margin: 0 var(--page-gutter);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

/* 分类项 */
.cat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-sm);
  padding: 0;
  font-size: var(--text-md);
  font-weight: 500;
  color: var(--color-ink);
}

.cat__disc {
  display: grid;
  place-items: center;
  width: 54px;
  height: 54px;
  border-radius: 50%;
  /* 四宫格统一翠绿体系（§1.4.7）；2026-11-21 取消渐变：圆底浅绿纯色 */
  background: var(--color-icon-green-bg);
  color: var(--color-accent);
}

.cat--on .cat__disc {
  box-shadow: 0 0 0 2px var(--color-accent);
}

.cat__icon {
  width: 26px;
  height: 26px;
}

/* 主体 */
.msg-area {
  display: flex;
  flex: 1;
  flex-direction: column;
  margin: var(--space-md) var(--page-gutter) 0;
}

.msg-area.is-empty {
  display: grid;
  place-items: center;
  padding-bottom: var(--space-3xl);
}

.msg-list {
  padding: var(--space-sm) var(--space-md) 0;
  overflow: hidden;
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.msg-group__label {
  display: block;
  padding: var(--space-sm) var(--space-xs) var(--space-2xs);
  font-size: var(--text-xs);
  font-weight: 700;
  color: var(--color-muted);
}

.msg-card {
  display: flex;
  align-items: flex-start;
  gap: var(--space-sm);
  width: 100%;
  padding: var(--space-md) var(--space-sm) var(--space-md) var(--space-xs);
  border-bottom: 1px solid var(--color-rule);
}

.msg-card:last-child {
  border-bottom: 0;
}

.msg-card__icon {
  display: grid;
  flex: none;
  place-items: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.msg-card__icon-img {
  width: 21px;
  height: 21px;
}

.msg-card__icon--green,
.msg-card__icon--orange,
.msg-card__icon--teal,
.msg-card__icon--blue {
  background: var(--color-icon-green-bg);
}

.msg-card__icon--alert {
  background: var(--color-alert-soft);
}

.msg-card__body {
  flex: 1;
  min-width: 0;
}

.msg-card__title {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.msg-card.is-read .msg-card__title {
  font-weight: 600;
  color: var(--color-ink-2);
}

.msg-card__summary {
  display: -webkit-box;
  margin-top: var(--space-3xs);
  overflow: hidden;
  font-size: var(--text-sm);
  line-height: 1.45;
  color: var(--color-muted);
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.msg-card__time {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.msg-card__dot {
  flex: none;
  width: 8px;
  height: 8px;
  margin-top: var(--space-xs);
  border-radius: 50%;
  background: var(--color-alert);
}

.msg-end {
  display: block;
  padding: var(--space-md) 0;
  text-align: center;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

/* 空态文案（图标 72×72 走全局 .empty-state .icon） */
.empty-state__text {
  font-size: var(--text-md);
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：消息列表加载即一次轻升（仅一次）。
 * 点按反馈：消息行按下微缩 + 底色过渡，过渡走令牌。 */
@keyframes msg-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > .stack {
  animation: msg-rise var(--dur-long) var(--ease-out) both;
}

.list-row {
  transition:
    background-color var(--dur-micro) var(--ease-out),
    transform var(--dur-micro) var(--ease-out);

  &:active {
    background-color: var(--color-paper-2);
    transform: scale(0.99);
  }
}
</style>
