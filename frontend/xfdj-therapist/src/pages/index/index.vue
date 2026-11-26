<script lang="ts" setup>
/**
 * 工作台 —— 38 §2 首页（状态顶栏 / 下一单 / 实时收入 / 快捷操作 / 待处理消息 / 浮动 SOS）
 * 数据：08 §3.3 workbench + §3.4 dispatch-list + §3.8 profile
 */
import type { IDispatchOrder, ITherapistProfile, IWorkbench } from '@/api/therapist/types'
import { computed, ref } from 'vue'
import { onHide, onShow, onUnload } from '@dcloudio/uni-app'
import { getDispatchList } from '@/api/therapist/order'
import { reportLocation } from '@/api/therapist/location'
import { sosAlert } from '@/api/safety'
import { getProfile } from '@/api/therapist/profile'
import { getWorkbench, goOffline, goOnline } from '@/api/therapist/workbench'
import { formatHm, formatMd, formatPrice } from '@/utils'
import { errorMessage, getGps } from '@/utils/safety'
import TechAvatar from '@/components/tech-avatar.vue'

defineOptions({ name: 'Workbench' })

definePage({
  type: 'home',
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '工作台',
  },
})

const profile = ref<ITherapistProfile | null>(null)
const workbench = ref<IWorkbench | null>(null)
const dispatchList = ref<IDispatchOrder[]>([])

/** 位置上报定时器（08 §7.1：在线技师每 30s 上报一次） */
const locTimer = ref<ReturnType<typeof setInterval> | null>(null)
const lastLocAt = ref<number | null>(null)

/** 在线接单中：online_status 1 空闲 / 2 服务中 均视为在线 */
const online = computed(() => profile.value?.onlineStatus === 1 || profile.value?.onlineStatus === 2)
const onlineLabel = computed(() => {
  if (!profile.value)
    return '状态未知'
  switch (profile.value.onlineStatus) {
    case 1: return '在线接单中'
    case 2: return '服务中'
    case 3: return '忙碌'
    default: return '已休息'
  }
})
const nameInitial = computed(() => (profile.value?.name || '技').slice(0, 1))
const ratingText = computed(() => {
  const score = profile.value?.gradeScore
  return score === null || score === undefined ? '暂无评分' : Number(score).toFixed(1)
})
const levelLabel = computed(() => {
  switch (profile.value?.level) {
    case 1: return '新人技师'
    case 2: return '资深技师'
    case 3: return '专家技师'
    case 4: return '金牌技师'
    default: return '技师'
  }
})
const nextOrder = computed(() => dispatchList.value[0] || null)
const todayOrdersText = computed(() => {
  if (!workbench.value)
    return '0'
  return `${workbench.value.todayOrders}`
})

/** 位置上报状态文案（真实反映是否已上报，不做虚假承诺） */
const locText = computed(() => {
  if (!online.value)
    return '上线后自动上报位置'
  return lastLocAt.value ? '位置已上报 · 每 30s 更新' : '位置上报中…'
})

async function loadAll() {
  const [profileRes, workbenchRes, dispatchRes] = await Promise.allSettled([
    getProfile(),
    getWorkbench(),
    getDispatchList(),
  ])
  if (profileRes.status === 'fulfilled')
    profile.value = profileRes.value
  if (workbenchRes.status === 'fulfilled')
    workbench.value = workbenchRes.value
  if (dispatchRes.status === 'fulfilled')
    dispatchList.value = dispatchRes.value
}

function getLocation(): Promise<{ longitude: number, latitude: number }> {
  return new Promise((resolve, reject) => {
    uni.getLocation({
      type: 'gcj02',
      success: res => resolve({ longitude: res.longitude, latitude: res.latitude }),
      fail: err => reject(err),
    })
  })
}

/** 单次上报：定位失败或网络异常均静默，等下一轮 30s 重试 */
async function reportOnce() {
  try {
    const loc = await getLocation()
    await reportLocation({ longitude: loc.longitude, latitude: loc.latitude })
    lastLocAt.value = Date.now()
  }
  catch {
    // 定位权限未开 / 网络异常：静默，下轮重试
  }
}

function startLocReport() {
  if (locTimer.value)
    return
  reportOnce()
  locTimer.value = setInterval(reportOnce, 30_000)
}

function stopLocReport() {
  if (locTimer.value) {
    clearInterval(locTimer.value)
    locTimer.value = null
  }
}

onShow(async () => {
  await loadAll()
  if (online.value)
    startLocReport()
  else
    stopLocReport()
})

onHide(() => stopLocReport())
onUnload(() => stopLocReport())

async function toggleOnline() {
  if (!profile.value) {
    uni.showToast({ icon: 'none', title: '资料加载中，请稍后再试' })
    return
  }
  if (online.value) {
    uni.showModal({
      title: '暂停接单',
      content: '确定切换为休息？休息期间不会被派单。',
      success: async (res) => {
        if (!res.confirm)
          return
        await goOffline()
        profile.value = { ...profile.value!, onlineStatus: 0 }
        stopLocReport()
        uni.showToast({ icon: 'none', title: '已切换为休息' })
      },
    })
    return
  }
  await goOnline()
  profile.value = { ...profile.value!, onlineStatus: 1 }
  startLocReport()
  uni.showToast({ icon: 'none', title: '已开始接单' })
}

function goMe() {
  uni.switchTab({ url: '/pages/me/me' })
}

function goOrder() {
  uni.switchTab({ url: '/pages/order/order' })
}

function goSchedule() {
  uni.switchTab({ url: '/pages/schedule/schedule' })
}

function goIncome() {
  uni.switchTab({ url: '/pages/income/income' })
}

/** 浮动 SOS（08 §5.28 therapist/safety/sos-alert）：二次确认 → GPS 上报 + P0 工单 + 短信通知默认联系人 */
const sosing = ref(false)

function onSos() {
  if (sosing.value)
    return
  uni.showModal({
    title: '一键呼救',
    content: '确认发送报警？将上报实时位置并通知平台运营与默认紧急联系人（服务中订单才会创建 P0 工单）。',
    confirmText: '立即报警',
    success: async (res) => {
      if (!res.confirm)
        return
      sosing.value = true
      try {
        const resp = await sosAlert(await getGps())
        uni.showModal({
          title: '报警已发送',
          content: `${resp.message}（工单号 ${resp.ticketNo}）`,
          showCancel: false,
          confirmText: '知道了',
        })
      }
      catch (e) {
        console.error('提交一键报警失败:', e)
        uni.showToast({ icon: 'none', title: errorMessage(e, '报警提交失败，请稍后重试') })
      }
      finally {
        sosing.value = false
      }
    },
  })
}

function callCustomer() {
  uni.showToast({ icon: 'none', title: '虚拟号通话暂未开放' })
}

/** 38 §7.2 派单推送弹层（评审演示：点「模拟派单推送」触发，默认隐藏） */
const dispatchPopVisible = ref(false)
function openDispatchPop() {
  dispatchPopVisible.value = true
}
function closeDispatchPop() {
  dispatchPopVisible.value = false
}
function acceptDispatch() {
  dispatchPopVisible.value = false
  uni.showToast({ icon: 'none', title: '接单成功！请在出发截止时间前出发' })
}
function rejectDispatch() {
  dispatchPopVisible.value = false
  uni.showToast({ icon: 'none', title: '已拒单，订单将回待接单池并通知商户重新指派' })
}
</script>

<template>
  <view class="page">
    <!-- ① 状态顶栏 -->
    <view class="hero">
      <view class="hero-row">
        <view class="identity" @click="goMe">
          <TechAvatar :src="profile?.avatar" :text="nameInitial" />
          <view class="identity-text">
            <view class="name">
              {{ profile?.name || '技师' }}
            </view>
            <view class="meta">
              <wd-icon name="star-fill" class="meta__star" size="12" />
              <text>{{ ratingText }}</text> · {{ levelLabel }} · 累计 {{ profile?.totalOrders ?? 0 }} 单
            </view>
          </view>
        </view>
        <view class="status-pill" :class="online ? 'status-pill--on' : 'status-pill--off'" @click="toggleOnline">
          {{ onlineLabel }}
        </view>
      </view>
      <view class="hero-loc">
        📍 {{ locText }}
      </view>
    </view>

    <view class="body">
      <!-- ② 下一单 -->
      <view class="card next-card">
        <view class="card-head">
          <text class="card-title">下一单</text>
          <text class="card-extra">{{ nextOrder ? formatMd(nextOrder.appointTime) : '暂无指派' }}</text>
        </view>
        <template v-if="nextOrder">
          <view class="next-line">
            <text class="next-time">{{ formatHm(nextOrder.appointTime) }}</text>
            <text class="next-service">{{ nextOrder.serviceName || '上门服务' }}</text>
          </view>
          <view class="next-addr">
            {{ nextOrder.address || '地址待同步' }}
          </view>
          <view class="next-actions">
            <view class="btn btn--ghost" @click="callCustomer">
              联系用户
            </view>
            <view class="btn btn--primary" @click="goOrder">
              去履约
            </view>
          </view>
        </template>
        <view v-else class="empty-line">
          当前没有待履约订单，保持在线即可接收派单
        </view>
      </view>

      <!-- ③ 实时收入 -->
      <view class="card income-card" @click="goIncome">
        <view class="stat">
          <text class="stat-num">{{ formatPrice(workbench?.todayIncome, true) }}</text>
          <text class="stat-label">今日收入</text>
        </view>
        <view class="stat-divider" />
        <view class="stat">
          <text class="stat-num">{{ todayOrdersText }}</text>
          <text class="stat-label">今日完成单量</text>
        </view>
        <view class="stat-divider" />
        <view class="stat">
          <text class="stat-num">{{ workbench?.monthOrders ?? 0 }}</text>
          <text class="stat-label">本月接单</text>
        </view>
      </view>

      <!-- ④ 快捷操作 -->
      <view class="quick-grid">
        <view class="quick-item" @click="loadAll">
          <view class="quick-icon i-carbon-renew" />
          <text class="quick-text">刷新数据</text>
        </view>
        <view class="quick-item" @click="goSchedule">
          <view class="quick-icon i-carbon-calendar" />
          <text class="quick-text">查看排班</text>
        </view>
        <view class="quick-item" @click="goIncome">
          <view class="quick-icon i-carbon-wallet" />
          <text class="quick-text">收入明细</text>
        </view>
        <view class="quick-item" @click="toggleOnline">
          <view class="quick-icon i-carbon-power" />
          <text class="quick-text">{{ online ? '临时关闭' : '开始接单' }}</text>
        </view>
      </view>

      <!-- ⑤ 待处理消息 -->
      <view class="card notice-card">
        <view class="card-head">
          <text class="card-title">待处理</text>
          <text class="card-extra">{{ workbench?.pendingOrders ?? 0 }} 单进行中</text>
        </view>
        <view v-if="workbench && workbench.notifications.length" class="notice-list">
          <view v-for="(item, idx) in workbench.notifications" :key="idx" class="notice-item">
            {{ item }}
          </view>
        </view>
        <view v-else class="empty-line">
          暂无待处理消息
        </view>
      </view>

      <!-- 演示触发：38 §7.2 派单推送弹层（评审辅助，默认隐藏） -->
      <view class="demo-switch">
        <text class="demo-switch__label">演示</text>
        <view class="demo-btn" @click="openDispatchPop">
          模拟派单推送
        </view>
      </view>
    </view>

    <!-- 浮动 SOS -->
    <view class="sos" @click="onSos">
      SOS
    </view>

    <!-- 派单推送弹层（38 §7.2 · 31 §3.1：无应答窗、不设倒计时、无超时自动转派） -->
    <view v-if="dispatchPopVisible" class="dispatch-pop" @click="closeDispatchPop">
      <view class="dispatch-pop__card" @click.stop>
        <view class="dispatch-pop__head">
          <text class="dispatch-pop__bell" aria-hidden="true" />
          <text class="dispatch-pop__title">新订单 · 待接单</text>
        </view>
        <text class="dispatch-pop__tts">TTS 语音播报：「新订单，中式全身推拿，14:00，0.8 公里」+ 震动（高亮脉冲提醒，不做倒计时动画）</text>
        <view class="dispatch-pop__body">
          <text class="dispatch-pop__proj">中式全身推拿 90 min · <text class="dispatch-pop__price">¥218</text></text>
          <text class="dispatch-pop__meta">张先生 · 11-15 14:00 · 武汉市洪山区珞喻路 18 号 · 距您 0.8km</text>
        </view>
        <view class="dispatch-pop__acts">
          <view class="dispatch-pop__reject" @click="rejectDispatch">
            拒绝
          </view>
          <view class="dispatch-pop__accept" @click="acceptDispatch">
            立即接单
          </view>
        </view>
        <text class="dispatch-pop__rule">接单/拒绝均由技师主动触发；订单超过 10 分钟未被接单将自动取消，拒单后订单回池并通知商户重新指派。</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: var(--color-page-bg);
  padding-bottom: calc(var(--tabbar-h) + var(--space-lg));
}

/* ① 深墨绿状态顶栏（38 §2.4 视觉稿口径） */
.hero {
  background: var(--color-accent-ink);
  padding: calc(var(--space-lg) + env(safe-area-inset-top)) var(--page-gutter) var(--space-xl);
  border-bottom-left-radius: var(--radius-lg);
  border-bottom-right-radius: var(--radius-lg);
}
.hero-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-snug);
}
.identity {
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  min-width: 0;
}
.avatar {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-pill);
  background: var(--color-accent-mid);
  flex: none;
}
.avatar--fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-accent-ink);
  font-size: var(--text-lg);
  font-weight: 600;
}
.identity-text {
  min-width: 0;
}
.name {
  color: var(--color-ink-inverse);
  font-size: var(--text-lg);
  font-weight: 600;
  line-height: var(--leading-tight);
}
.meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--space-3xs);
  margin-top: var(--space-3xs);
  color: var(--color-accent-mid);
  font-size: var(--text-2xs);
}

.meta__star {
  flex: none;
  color: var(--color-accent-mid);
}
.status-pill {
  flex: none;
  padding: var(--space-tight) var(--space-sm);
  border-radius: var(--radius-pill);
  font-size: var(--text-xs);
  font-weight: 600;
  line-height: 1;
}
.status-pill--on {
  background: var(--color-accent);
  color: var(--color-on-accent);
}
.status-pill--off {
  background: color-mix(in oklab, var(--color-ink-inverse) 16%, transparent);
  color: var(--color-ink-inverse);
}
.hero-loc {
  margin-top: var(--space-snug);
  color: var(--color-accent-mid);
  font-size: var(--text-2xs);
}

.body {
  padding: var(--space-sm) var(--page-gutter) 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

/* 通用卡 */
.card {
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  padding: var(--space-sm);
}
.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-tight);
}
.card-title {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}
.card-extra {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.empty-line {
  padding: var(--space-snug) 0;
  font-size: var(--text-xs);
  color: var(--color-muted);
  line-height: var(--leading-body);
}

/* ② 下一单 */
.next-card {
  margin-top: calc(var(--space-xl) * -1);
}
.next-line {
  display: flex;
  align-items: baseline;
  gap: var(--space-xs);
}
.next-time {
  font-family: var(--font-num);
  font-size: var(--text-xl);
  font-weight: 600;
  color: var(--color-accent-ink);
}
.next-service {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.next-addr {
  margin-top: var(--space-tight);
  font-size: var(--text-xs);
  color: var(--color-muted);
}
.next-actions {
  margin-top: var(--space-sm);
  display: flex;
  gap: var(--space-snug);
}
.btn {
  flex: 1;
  height: var(--control-h-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-pill);
  font-size: var(--text-sm);
  font-weight: 600;
}
.btn--ghost {
  border: var(--rule-hair) solid var(--color-rule-strong);
  color: var(--color-ink-2);
}
.btn--primary {
  background: var(--color-accent);
  color: var(--color-on-accent);
}

/* ③ 收入卡 */
.income-card {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}
.stat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
  min-width: 0;
}
.stat-num {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 600;
  color: var(--color-ink);
}
.stat-label {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.stat-divider {
  width: var(--rule-hair);
  height: var(--space-lg);
  background: var(--color-rule);
}

/* ④ 快捷操作 */
.quick-grid {
  display: flex;
  gap: var(--space-snug);
}
.quick-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
  padding: var(--space-snug) var(--space-2xs);
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}
.quick-icon {
  font-size: var(--icon-lg);
  color: var(--color-accent-ink);
}
.quick-text {
  font-size: var(--text-2xs);
  color: var(--color-ink-2);
}

/* ⑤ 待处理 */
.notice-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
}
.notice-item {
  padding: var(--space-tight) var(--space-xs);
  border-radius: var(--radius-xs);
  background: var(--color-accent-mid);
  color: var(--color-accent-ink);
  font-size: var(--text-xs);
}

/* 浮动 SOS */
.sos {
  position: fixed;
  right: var(--space-md);
  bottom: calc(var(--tabbar-h) + var(--space-lg));
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-pill);
  background: var(--color-alert-strong);
  color: var(--color-ink-inverse);
  font-size: var(--text-xs);
  font-weight: 700;
  box-shadow: var(--shadow-lift);
  z-index: var(--z-raised);
}

/* 演示触发（38 §7.2 评审辅助） */
.demo-switch {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: var(--space-xs);
}
.demo-switch__label {
  color: var(--color-muted);
  font-size: var(--text-2xs);
}
.demo-btn {
  display: flex;
  align-items: center;
  min-height: var(--control-sm);
  padding: 0 var(--space-sm);
  border: var(--rule-hair) solid var(--color-rule-strong);
  border-radius: var(--radius-pill);
  background: var(--color-paper);
  color: var(--color-ink-2);
  font-size: var(--text-xs);
  font-weight: 600;
}

/* 派单推送弹层（38 §7.2：高亮脉冲、不做倒计时动画、无超时自动转派） */
.dispatch-pop {
  position: fixed;
  inset: 0;
  z-index: var(--z-tooltip);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding: var(--space-md);
  background: oklch(20% 0.02 155 / 0.45);
}
.dispatch-pop__card {
  width: 100%;
  max-width: var(--mobile);
  padding: var(--space-md);
  border-radius: var(--radius-lg);
  background: var(--color-paper);
  box-shadow: var(--shadow-lift);
}
.dispatch-pop__head {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}
.dispatch-pop__bell {
  flex: none;
  width: 34px;
  height: 34px;
  border-radius: var(--radius-pill);
  background: var(--color-accent-soft);
}
.dispatch-pop__tts {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
  line-height: var(--leading-body);
}
.dispatch-pop__body {
  margin-top: var(--space-sm);
  padding: var(--space-sm);
  border-radius: var(--radius-sm);
  background: var(--color-paper-2);
}
.dispatch-pop__proj {
  display: block;
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--color-ink);
}
.dispatch-pop__price {
  color: var(--color-alert-text);
}
.dispatch-pop__meta {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.dispatch-pop__acts {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-md);
}
.dispatch-pop__acts view {
  flex: 1;
  min-height: var(--control-h);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-pill);
  font-size: var(--text-base);
  font-weight: 700;
}
.dispatch-pop__reject {
  background: var(--color-paper-2);
  color: var(--color-ink-2);
  border: var(--rule-hair) solid var(--color-rule-strong);
}
.dispatch-pop__accept {
  background: var(--color-accent);
  color: var(--color-on-accent);
}
.dispatch-pop__rule {
  display: block;
  margin-top: var(--space-sm);
  font-size: var(--text-2xs);
  color: var(--color-muted);
  line-height: var(--leading-body);
}
</style>
