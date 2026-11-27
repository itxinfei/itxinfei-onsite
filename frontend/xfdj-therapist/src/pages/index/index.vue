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
import { getProfile } from '@/api/therapist/profile'
import { getWorkbench, goOffline, goOnline } from '@/api/therapist/workbench'
import { useSos } from '@/hooks/useSos'
import { formatHm, formatMd, formatPrice } from '@/utils'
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
const loading = ref(false)
const loadError = ref(false)
const partialError = ref(false)
const workbenchLoaded = ref(false)
const dispatchLoaded = ref(false)
const submitting = ref(false)
const initialLoading = computed(() => loading.value && !profile.value && !workbench.value && dispatchList.value.length === 0)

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
const totalOrdersText = computed(() => profile.value ? `${profile.value.totalOrders}` : '—')
const ratingText = computed(() => {
  const score = profile.value?.gradeScore
  return score === null || score === undefined ? (profile.value ? '暂无评分' : '—') : Number(score).toFixed(1)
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
const todayIncomeText = computed(() => workbench.value ? formatPrice(workbench.value.todayIncome, true) : '—')
const todayOrdersText = computed(() => workbench.value ? `${workbench.value.todayOrders}` : '—')
const monthOrdersText = computed(() => workbench.value ? `${workbench.value.monthOrders}` : '—')
const pendingOrdersText = computed(() => workbench.value ? `${workbench.value.pendingOrders}` : '—')

/** 位置上报状态文案（真实反映是否已上报，不做虚假承诺） */
const locText = computed(() => {
  if (!online.value)
    return '上线后自动上报位置'
  return lastLocAt.value ? '位置已上报 · 每 30s 更新' : '位置上报中…'
})

async function loadAll() {
  if (loading.value)
    return
  loading.value = true
  loadError.value = false
  partialError.value = false
  try {
    const [profileRes, workbenchRes, dispatchRes] = await Promise.allSettled([
      getProfile(),
      getWorkbench(),
      getDispatchList(),
    ])
    const results = [profileRes, workbenchRes, dispatchRes]
    loadError.value = results.every(r => r.status === 'rejected')
    partialError.value = !loadError.value && results.some(r => r.status === 'rejected')
    if (profileRes.status === 'fulfilled')
      profile.value = profileRes.value
    if (workbenchRes.status === 'fulfilled') {
      workbench.value = workbenchRes.value
      workbenchLoaded.value = true
    }
    if (dispatchRes.status === 'fulfilled') {
      dispatchList.value = dispatchRes.value
      dispatchLoaded.value = true
    }
  }
  finally {
    loading.value = false
  }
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
  if (submitting.value)
    return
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
        submitting.value = true
        try {
          await goOffline()
          profile.value = { ...profile.value!, onlineStatus: 0 }
          stopLocReport()
          uni.showToast({ icon: 'none', title: '已切换为休息' })
        }
        catch {
          uni.showToast({ icon: 'none', title: '切换失败，请稍后重试' })
        }
        finally {
          submitting.value = false
        }
      },
    })
    return
  }
  submitting.value = true
  try {
    await goOnline()
    profile.value = { ...profile.value!, onlineStatus: 1 }
    startLocReport()
    uni.showToast({ icon: 'none', title: '已开始接单' })
  }
  catch {
    uni.showToast({ icon: 'none', title: '切换失败，请稍后重试' })
  }
  finally {
    submitting.value = false
  }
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

/**
 * 浮动 SOS —— 与「我的 · 安全中心」共用 `hooks/useSos`（08 §5.28 therapist/safety/sos-alert：
 * 二次确认 → GPS 上报 + P0 工单 + 短信通知默认联系人），避免同一链路两处各写一遍。
 */
const { sosing, onSos } = useSos()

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
  <view class="page page--scroll">
    <!-- ① 状态顶栏 -->
    <view class="hero">
      <view class="hero-row">
        <button class="identity" @click="goMe" hover-class="press-hover" :hover-stay-time="80">
          <TechAvatar :src="profile?.avatar" :text="nameInitial" size="md" />
          <view class="identity-text">
            <view class="name">
              {{ profile?.name || '技师' }}
            </view>
            <view class="meta">
              <wd-icon name="star-fill" class="meta__star" size="12" />
              <text>{{ ratingText }}</text> · {{ levelLabel }} · 累计 {{ totalOrdersText }} 单
            </view>
          </view>
        </button>
        <button class="status-pill" :class="online ? 'status-pill--on' : 'status-pill--off'" :disabled="submitting" @click="toggleOnline" hover-class="press-hover" :hover-stay-time="80">
          {{ submitting ? '切换中…' : onlineLabel }}
        </button>
      </view>
      <view class="hero-loc">
        <wd-icon name="location" class="hero-loc__icon" size="12" aria-hidden="true" />
        {{ locText }}
      </view>
    </view>

    <view class="body">
      <view v-if="loading" class="load-state" role="status" aria-live="polite">
        正在更新工作台…
      </view>
      <view v-else-if="loadError" class="load-state load-state--error" role="alert">
        <text>工作台数据加载失败，请检查网络。</text>
        <button class="link-more" @click="loadAll">
          重新加载
        </button>
      </view>
      <view v-else-if="partialError" class="load-state" role="alert">
        部分数据加载失败，已保留可用内容。
      </view>

      <template v-if="!loadError && !initialLoading">
        <!-- ② 下一单 -->
        <view class="card next-card">
          <view class="card-head">
            <text class="card-title">下一单</text>
            <text class="card-extra">{{ dispatchLoaded ? (nextOrder ? formatMd(nextOrder.appointTime) : '暂无指派') : '加载失败' }}</text>
          </view>
          <template v-if="dispatchLoaded">
            <template v-if="nextOrder">
              <view class="next-line">
                <text class="next-time">{{ formatHm(nextOrder.appointTime) }}</text>
                <text class="next-service">{{ nextOrder.serviceName || '上门服务' }}</text>
              </view>
              <view class="next-addr">
                {{ nextOrder.address || '地址待同步' }}
              </view>
              <view class="next-actions">
                <button class="btn btn--ghost" @click="callCustomer" hover-class="press-hover" :hover-stay-time="80">
                  联系用户
                </button>
                <button class="btn btn--primary" @click="goOrder" hover-class="press-hover" :hover-stay-time="80">
                  去履约
                </button>
              </view>
            </template>
            <view v-else class="empty-line">
              当前没有待履约订单，保持在线即可接收派单
            </view>
          </template>
          <view v-else class="empty-line" role="alert">
            下一单加载失败，请刷新重试
          </view>
        </view>

        <!-- ③ 实时收入 -->
        <button class="card income-card" @click="goIncome" hover-class="press-hover" :hover-stay-time="80">
          <view class="stat">
            <text class="stat-num">{{ todayIncomeText }}</text>
            <text class="stat-label">今日收入</text>
          </view>
          <view class="stat-divider" />
          <view class="stat">
            <text class="stat-num">{{ todayOrdersText }}</text>
            <text class="stat-label">今日完成单量</text>
          </view>
          <view class="stat-divider" />
          <view class="stat">
            <text class="stat-num">{{ monthOrdersText }}</text>
            <text class="stat-label">本月接单</text>
          </view>
        </button>

        <!-- ④ 快捷操作 -->
        <view class="quick-grid">
          <button class="quick-item" :disabled="loading" @click="loadAll" hover-class="press-hover" :hover-stay-time="80">
            <view class="quick-icon i-carbon-renew" aria-hidden="true" />
            <text class="quick-text">刷新数据</text>
          </button>
          <button class="quick-item" @click="goSchedule" hover-class="press-hover" :hover-stay-time="80">
            <view class="quick-icon i-carbon-calendar" aria-hidden="true" />
            <text class="quick-text">查看排班</text>
          </button>
          <button class="quick-item" @click="goIncome" hover-class="press-hover" :hover-stay-time="80">
            <view class="quick-icon i-carbon-wallet" aria-hidden="true" />
            <text class="quick-text">收入明细</text>
          </button>
          <button class="quick-item" :disabled="submitting" @click="toggleOnline" hover-class="press-hover" :hover-stay-time="80">
            <view class="quick-icon i-carbon-power" aria-hidden="true" />
            <text class="quick-text">{{ online ? '临时关闭' : '开始接单' }}</text>
          </button>
        </view>

        <!-- ⑤ 待处理消息 -->
        <view class="card notice-card">
          <view class="card-head">
            <text class="card-title">待处理</text>
            <text class="card-extra">{{ workbenchLoaded ? `${pendingOrdersText} 单进行中` : '进行中订单 —' }}</text>
          </view>
          <view v-if="workbenchLoaded && workbench && workbench.notifications.length" class="notice-list">
            <view v-for="(item, idx) in workbench.notifications" :key="idx" class="notice-item">
              {{ item }}
            </view>
          </view>
          <view v-else-if="workbenchLoaded" class="empty-line">
            暂无待处理消息
          </view>
          <view v-else class="empty-line" role="alert">
            待处理消息加载失败，请刷新重试
          </view>
        </view>

        <!-- 演示触发：38 §7.2 派单推送弹层（评审辅助，默认隐藏） -->
        <view class="demo-switch">
          <text class="demo-switch__label">演示</text>
          <button class="demo-btn" @click="openDispatchPop" hover-class="press-hover" :hover-stay-time="80">
            模拟派单推送
          </button>
        </view>
      </template>
    </view>

    <!-- 浮动 SOS -->
    <button class="sos" :disabled="sosing" :aria-label="sosing ? '报警提交中' : '一键呼救'" @click="onSos" hover-class="press-hover" :hover-stay-time="80">
      {{ sosing ? '提交中' : 'SOS' }}
    </button>

    <!-- 派单推送弹层（38 §7.2 · 31 §3.1：无应答窗、不设倒计时、无超时自动转派） -->
    <view v-if="dispatchPopVisible" class="dispatch-pop" @click="closeDispatchPop" hover-class="press-hover" :hover-stay-time="80">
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
          <button class="dispatch-pop__reject" @click="rejectDispatch" hover-class="press-hover" :hover-stay-time="80">
            拒绝
          </button>
          <button class="dispatch-pop__accept" @click="acceptDispatch" hover-class="press-hover" :hover-stay-time="80">
            立即接单
          </button>
        </view>
        <text class="dispatch-pop__rule">接单/拒绝均由技师主动触发；订单超过 10 分钟未被接单将自动取消，拒单后订单回池并通知商户重新指派。</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 页面骨架 .page--scroll 由 app-shell 提供 */

button {
  margin: 0;
  padding: 0;
  border: 0;
  background: transparent;
  color: inherit;
  font: inherit;
  line-height: inherit;
}

button::after {
  border: 0;
}

button:focus-visible {
  outline: 2px solid var(--color-focus);
  outline-offset: 2px;
}

button:disabled {
  opacity: 0.6;
}

.load-state {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-xs);
  color: var(--color-muted);
  font-size: var(--text-xs);
}

.load-state--error {
  color: var(--color-alert-text);
}

.load-state button {
  min-height: var(--control-h-lg);
  color: var(--color-accent-ink);
  font-weight: 600;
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
  text-align: left;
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
  min-height: var(--control-h-lg);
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
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-snug);
  color: var(--color-accent-mid);
  font-size: var(--text-2xs);
}

.hero-loc__icon {
  flex: none;
}

.body {
  padding: var(--space-sm) var(--page-gutter) 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

/* 通用卡 */
/* .card / .card-head / .card-title / .card-extra / .empty-line 外观由 app-shell 提供 */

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
/* .btn / .btn--ghost / .btn--primary 外观由 app-shell 提供 */

.next-actions .btn {
  min-height: var(--control-h-lg);
}

/* ③ 收入卡 */
.income-card {
  width: 100%;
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
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-snug);
}
.quick-item {
  min-width: 0;
  min-height: var(--control-h-lg);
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
  width: var(--icon-empty);
  height: var(--icon-empty);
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
  min-height: var(--control-h-lg);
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
.dispatch-pop__acts button {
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
