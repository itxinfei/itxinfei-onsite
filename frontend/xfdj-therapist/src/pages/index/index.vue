<script lang="ts" setup>
/**
 * 工作台 —— 38 §2 首页（状态顶栏 / 下一单 / 实时收入 / 快捷操作 / 待处理消息 / 浮动 SOS）
 * 数据：08 §3.3 workbench + §3.4 dispatch-list + §3.8 profile
 */
import FgTabbar from '@/tabbar/index.vue'
import type { IDispatchOrder, ITherapistProfile, IWorkbench } from '@/api/therapist/types'
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getDispatchList } from '@/api/therapist/order'
import { getProfile } from '@/api/therapist/profile'
import { getWorkbench, goOffline, goOnline } from '@/api/therapist/workbench'
import { useSos } from '@/hooks/useSos'
import { asArray, formatHm, formatMd, formatPrice } from '@/utils'
import TechAvatar from '@/components/tech-avatar.vue'
import { useLocationReport } from '@/composables/use-location-report'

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
const refreshError = ref(false)
const partialError = ref(false)
const workbenchLoaded = ref(false)
const dispatchLoaded = ref(false)
const submitting = ref(false)
const initialLoading = computed(() => loading.value && !profile.value && !workbench.value && dispatchList.value.length === 0)

/** 在线接单中：online_status 1 空闲 / 2 服务中 均视为在线 */
const online = computed(() => profile.value?.onlineStatus === 1 || profile.value?.onlineStatus === 2)
const { locText, locationError, reportOnce, openLocationSettings, activate, sync: syncLocationReport } = useLocationReport(online)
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

async function loadAll() {
  if (loading.value)
    return
  const hadData = Boolean(profile.value || workbench.value || dispatchList.value.length)
  loading.value = true
  loadError.value = false
  refreshError.value = false
  partialError.value = false
  try {
    const [profileRes, workbenchRes, dispatchRes] = await Promise.allSettled([
      getProfile(),
      getWorkbench(),
      getDispatchList(),
    ])
    const results = [profileRes, workbenchRes, dispatchRes]
    const allFailed = results.every(r => r.status === 'rejected')
    loadError.value = allFailed && !hadData
    refreshError.value = allFailed && hadData
    partialError.value = !allFailed && results.some(r => r.status === 'rejected')
    if (profileRes.status === 'fulfilled')
      profile.value = profileRes.value
    if (workbenchRes.status === 'fulfilled') {
      workbench.value = workbenchRes.value
      workbenchLoaded.value = true
    }
    if (dispatchRes.status === 'fulfilled') {
      dispatchList.value = asArray<IDispatchOrder>(dispatchRes.value)
      dispatchLoaded.value = true
    }
  }
  finally {
    loading.value = false
  }
}

onShow(async () => {
  activate()
  await loadAll()
  syncLocationReport()
})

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
          syncLocationReport()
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
    syncLocationReport()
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
</script>

<template>
  <view class="page page--scroll">
    <FgTabbar />
    <!-- ① 状态顶栏 -->
    <view class="hero">
      <view class="hero-row">
        <button class="identity" hover-class="press-hover" :hover-stay-time="80" @click="goMe">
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
        <button class="status-pill" :class="online ? 'status-pill--on' : 'status-pill--off'" :disabled="submitting" hover-class="press-hover" :hover-stay-time="80" @click="toggleOnline">
          {{ submitting ? '切换中…' : onlineLabel }}
        </button>
      </view>
      <view class="hero-loc" :class="{ 'hero-loc--error': locationError }" role="status" aria-live="polite">
        <wd-icon name="location" class="hero-loc__icon" size="12" aria-hidden="true" />
        <text class="hero-loc__text">{{ locText }}</text>
        <template v-if="locationError && online">
          <button class="hero-loc__action" @click="reportOnce">
            重试
          </button>
          <button class="hero-loc__action" @click="openLocationSettings">
            设置
          </button>
        </template>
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
      <view v-else-if="refreshError" class="load-state load-state--error" role="alert">
        <text>刷新失败，已保留上次数据。</text>
        <button class="link-more" @click="loadAll">
          重试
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
                <button class="btn btn--ghost" hover-class="press-hover" :hover-stay-time="80" @click="callCustomer">
                  联系用户
                </button>
                <button class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @click="goOrder">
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
        <button class="card income-card" hover-class="press-hover" :hover-stay-time="80" @click="goIncome">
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
          <button class="quick-item" :disabled="loading" hover-class="press-hover" :hover-stay-time="80" @click="loadAll">
            <view class="quick-icon i-carbon-renew" aria-hidden="true" />
            <text class="quick-text">刷新数据</text>
          </button>
          <button class="quick-item" hover-class="press-hover" :hover-stay-time="80" @click="goSchedule">
            <view class="quick-icon i-carbon-calendar" aria-hidden="true" />
            <text class="quick-text">查看排班</text>
          </button>
          <button class="quick-item" hover-class="press-hover" :hover-stay-time="80" @click="goIncome">
            <view class="quick-icon i-carbon-wallet" aria-hidden="true" />
            <text class="quick-text">收入明细</text>
          </button>
          <button class="quick-item" :disabled="submitting" hover-class="press-hover" :hover-stay-time="80" @click="toggleOnline">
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
          <view v-if="workbenchLoaded && workbench && workbench.notifications?.length" class="notice-list">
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
      </template>
    </view>

    <!-- 浮动 SOS -->
    <button class="sos" :disabled="sosing" :aria-label="sosing ? '报警提交中' : '一键呼救'" hover-class="press-hover" :hover-stay-time="80" @click="onSos">
      {{ sosing ? '提交中' : 'SOS' }}
    </button>
  </view>
</template>

<style lang="scss" scoped src="./workbench.scss"></style>
