<script lang="ts" setup>
// 消息中心：1:1 复刻 docs/prototypes/c-message.html
// 结构：浅绿页头（消息通知 + 清除未读 + 消息管理）+ 4 分类宫格 + 空态/分组列表 + toast
// 数据：08 §2.9 通知接口；未登录回落示例，接口失败显示重试，成功空列表保持空态
// 拆分：分类宫格与消息行各自成组件（13 §19.2 页面 ≤400 行）
import FgTabbar from '@/tabbar/index.vue'
import { computed, reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getNotificationList, readAllNotifications } from '@/api/notification'
import type { INotificationItem } from '@/api/notification'
import { allowGuest } from '@/utils/guest'
import { useTokenStore } from '@/stores/token'
import { useUnreadNotice } from '@/hooks/useUnreadNotice'
import { aggregateCatBadges } from '@/utils/notice-badge'
import MsgCard from './_components/msg-card.vue'
import MsgCatGrid from './_components/msg-cat-grid.vue'

defineOptions({ name: 'MessageList' })

definePage({
  style: {
    // 原型是自定义页头（.page-head--tall），无原生导航栏
    navigationStyle: 'custom',
  },
})

type MsgType = 'order' | 'activity' | 'system' | 'ticket' | 'refund'

interface Msg {
  id: string
  type: MsgType
  title: string
  summary: string
  time: string
  group: '今天' | '昨天' | '更早'
  unread: boolean
  link?: string | null
}

/** 分类键由聚合函数返回值推导，保证与 utils/notice-badge 单一来源 */
type CatKey = keyof ReturnType<typeof aggregateCatBadges>

/** 订单服务含交易/售后三类（order/ticket/refund），保留 09 §6.2.7 五类数据口径 */
const CAT_TYPES: Record<CatKey, MsgType[]> = {
  order: ['order', 'ticket', 'refund'],
  activity: ['activity'],
  system: ['system'],
  service: [],
}

const GROUP_ORDER = ['今天', '昨天', '更早'] as const

/* ---- 08 通知 → 页面五类映射与时间分组 ---- */

/** 08 type（1售后 2系统 3活动 4工单 5退款）→ 页面消息类型 */
const NOTIFY_TYPE_MAP: Record<number, MsgType> = {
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
    link: n.link,
  }
}

const remote = ref<Msg[]>([])
const usingRemote = ref(false)
const loading = ref(false)
const loadError = ref(false)

/* 未读角标：接口未读数 → tabbar 总数 + 分类角标（30 §9.9） */
const { unreadByType, refresh: refreshUnread } = useUnreadNotice()

/**
 * 分类未读数（30 §9.9）：订单服务=售后+工单+退款，活动/系统各计本类，客服不计。
 * 聚合口径集中在 utils/notice-badge（与 CAT_TYPES 同源），页面只做绑定。
 */
const catBadges = computed(() => aggregateCatBadges(unreadByType.value))

async function loadData() {
  if (loading.value)
    return
  const tokenStore = useTokenStore()
  if (!tokenStore.hasLogin && !allowGuest()) {
    usingRemote.value = false
    loadError.value = false
    return
  }
  loading.value = true
  loadError.value = false
  try {
    const res = await getNotificationList({ pageNum: 1, pageSize: 50 })
    remote.value = (res.records ?? []).map(toMsg)
    usingRemote.value = true
  }
  catch (e) {
    console.error('加载消息通知失败:', e)
    remote.value = []
    usingRemote.value = false
    loadError.value = true
  }
  finally {
    loading.value = false
  }
  void refreshUnread()
}

onLoad(loadData)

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
  const catLabel = { order: '订单服务', activity: '活动通知', system: '系统通知', service: '在线客服' }[activeCat.value]
  return `暂无${catLabel ?? ''}消息`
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
  if (!m.link) {
    say('该通知暂无详情')
    return
  }
  if (!m.link.startsWith('/pages/')) {
    say('该通知暂不支持在小程序内打开')
    return
  }
  uni.navigateTo({
    url: m.link,
    fail: () => say('通知详情暂时无法打开'),
  })
}

/** 全部已读（08 §2.9 PUT notification/read-all） */
async function handleClear() {
  if (loading.value || loadError.value)
    return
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
      say('清除未读失败，请稍后重试')
      return
    }
  }
  source.value.forEach((m) => {
    m.unread = false
  })
  say(usingRemote.value ? `已清除 ${n} 条未读消息` : `已清除 ${n} 条示例消息的未读标记`)
  void refreshUnread()
}

function handleManage() {
  say('消息管理在后续版本开放')
}
</script>

<template>
  <view class="app app--column">
    <FgTabbar />
    <!-- 浅绿页头：标题 + 清除未读 + 消息管理 -->
    <app-page-head title="消息通知" modifier="page-head--tall" :back="false">
      <template #right>
        <view class="head-clear head-action" hover-class="press-hover" :hover-stay-time="80" @click="handleClear">
          <image class="icon" src="/static/proto/icons/msg-clear-ink2.svg" mode="aspectFit" />
          <text class="head-action__text">清除未读</text>
        </view>
        <view class="head-manage" hover-class="press-hover" :hover-stay-time="80" @click="handleManage">
          <image class="icon" src="/static/proto/icons/msg-manage-ink.svg" mode="aspectFit" />
          <text class="head-manage__text">消息管理</text>
        </view>
      </template>
    </app-page-head>

    <!-- 分类入口宫格（角标口径 30 §9.9：订单服务=售后+工单+退款，活动/系统各计本类） -->
    <MsgCatGrid class="rise" :active="activeCat" :badges="catBadges" @pick="handleCat" />

    <!-- 主体：默认空态；点分类后展示分组消息列表 -->
    <view class="msg-area rise rise--d1" :class="{ 'is-empty': isEmpty || loading || loadError }" :aria-busy="loading">
      <view v-if="loading" class="empty-state" role="status">
        <text class="empty-state__text">消息加载中…</text>
      </view>
      <view v-else-if="loadError" class="empty-state" role="alert">
        <text class="empty-state__text">消息加载失败，请检查网络后重试</text>
        <view class="btn btn--primary btn--sm" @click="loadData" hover-class="press-hover" :hover-stay-time="80">
          重新加载
        </view>
      </view>
      <view v-else-if="!isEmpty" class="msg-list">
        <template v-for="g in groups" :key="g.label">
          <text class="msg-group__label">{{ g.label }}</text>
          <MsgCard
            v-for="m in g.items"
            :key="m.id"
            :type="m.type"
            :title="m.title"
            :summary="m.summary"
            :time="m.time"
            :unread="m.unread"
            @open="handleCard(m)"
          />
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
/* 口径：docs/prototypes/c-message.html <style>
 * 分类宫格与消息行样式已随组件搬走，本页只留页头「消息管理」胶囊、列表容器与空态文案 */

/* 页头「消息管理」：图标+文字胶囊，区别于单图标的共享 .head-icon（34×34 grid 撑不下双节点）。
 * 外观对齐共享 .head-action 白卡 pill；::after 透明外扩把命中区补到 ≥44 高。 */
.head-manage {
  position: relative;
  display: inline-flex;
  flex: none;
  gap: var(--space-2xs);
  align-items: center;
  min-height: var(--control-h-sm);
  padding: 0 var(--space-sm);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-2);
  white-space: nowrap;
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

/* 主体容器 */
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

/* 列表卡（分组标题 + 消息行，行样式在 msg-card 组件内） */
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

.msg-end {
  display: block;
  padding: var(--space-md) 0;
  font-size: var(--text-xs);
  color: var(--color-muted);
  text-align: center;
}

/* 空态文案（图标 72×72 走全局 .empty-state .icon） */
.empty-state__text {
  font-size: var(--text-md);
}
</style>
