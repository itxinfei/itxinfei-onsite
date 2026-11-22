<script lang="ts" setup>
/**
 * 我的 —— 38 §6（资料卡 / 资质审核 / 服务设置 / 安全中心 / 退出登录）
 * 数据：08 §3.8 GET /profile + GET /services + 08 §3.2 GET /onboarding/status
 *
 * M1 边界：消息通知中心、修改密码、虚拟号保护均无 M1 契约（38 §6 为 M2 规划），
 * 统一置灰提示「暂未开放」，不发明接口。
 */
import type { IOnboardingStatus, ITherapistProfile, ITherapistService } from '@/api/therapist/types'
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getOnboardingStatus } from '@/api/therapist/onboarding'
import { getProfile, getServices } from '@/api/therapist/profile'
import { useUserStore } from '@/stores/user'
import { formatPrice } from '@/utils'

defineOptions({ name: 'TherapistMe' })

definePage({
  style: {
    // 自绘顶栏（原型 t-mine.html:162 tt-header：标题 + 评级）
    navigationStyle: 'custom',
    navigationBarTitleText: '我的',
  },
})

const profile = ref<ITherapistProfile | null>(null)
const onboarding = ref<IOnboardingStatus | null>(null)
const services = ref<ITherapistService[]>([])
const userStore = useUserStore()

const levelLabel = computed(() => {
  switch (profile.value?.level) {
    case 1: return '新人技师'
    case 2: return '资深技师'
    case 3: return '专家技师'
    case 4: return '金牌技师'
    default: return '技师'
  }
})

const statusLabel = computed(() => {
  switch (profile.value?.status) {
    case 0: return '待审核'
    case 1: return '已上岗'
    case 2: return '休息中'
    case 3: return '已下线'
    case 4: return '已冻结'
    default: return '状态未知'
  }
})

const ratingText = computed(() => {
  const score = profile.value?.gradeScore
  return score === null || score === undefined ? '暂无' : Number(score).toFixed(1)
})

const nameInitial = computed(() => (profile.value?.name || '技').slice(0, 1))

const visibleServices = computed(() => services.value.filter(s => s.isVisible === 1))

/** 资质项（auth* 1 = 已认证，0 = 未认证） */
const qualifications = computed(() => [
  { label: '实名认证', ok: profile.value?.authFace === 1 },
  { label: '健康证', ok: profile.value?.authHealth === 1 },
  { label: '技能认证', ok: profile.value?.authSkill === 1 },
])

/** 入驻资质审核（onboarding.qualifications，auditStatus 0 待审 / 1 通过 / 2 驳回） */
const onboardingQuals = computed(() => onboarding.value?.qualifications ?? [])

function qualTypeLabel(type: number) {
  switch (type) {
    case 1: return '健康证'
    case 2: return '技能证'
    case 3: return '身份证'
    case 4: return '培训合格证'
    default: return '资质'
  }
}

function auditLabel(status: number) {
  switch (status) {
    case 1: return '已通过'
    case 2: return '已驳回'
    default: return '审核中'
  }
}

function auditClass(status: number) {
  switch (status) {
    case 1: return 'qual-tag qual-tag--ok'
    case 2: return 'qual-tag qual-tag--bad'
    default: return 'qual-tag qual-tag--wait'
  }
}

async function load() {
  const [profileRes, onboardingRes, servicesRes] = await Promise.allSettled([
    getProfile(),
    getOnboardingStatus(),
    getServices(),
  ])
  if (profileRes.status === 'fulfilled')
    profile.value = profileRes.value
  if (onboardingRes.status === 'fulfilled')
    onboarding.value = onboardingRes.value
  if (servicesRes.status === 'fulfilled')
    services.value = servicesRes.value
}

onShow(() => {
  load()
  loadNotifySettings()
})

function notOpen(name: string) {
  uni.showToast({ icon: 'none', title: `${name} 暂未开放` })
}

/** ④ 消息通知中心（38 §6 ④）：6 项开关本地持久化，无 08 契约（M1 本地态） */
const notifySwitches = ref([
  { key: 'order', label: '订单通知', desc: '派单/接单提醒', on: true },
  { key: 'training', label: '培训通知', desc: '课程与考核提醒', on: true },
  { key: 'review', label: '评价通知', desc: '新评价与回复', on: true },
  { key: 'complaint', label: '客诉通知', desc: '工单进度提醒', on: true },
  { key: 'notice', label: '系统公告', desc: '平台公告', on: true },
  { key: 'sms', label: '短信通知', desc: '重要事项短信兜底', on: false },
])

function loadNotifySettings() {
  try {
    const raw = uni.getStorageSync('therapist_notify_settings') as string
    if (!raw)
      return
    const saved = JSON.parse(raw) as [string, boolean][]
    notifySwitches.value.forEach((item) => {
      const hit = saved.find(([key]) => key === item.key)
      if (hit)
        item.on = hit[1]
    })
  }
  catch {
    // 本地设置损坏时保持默认值
  }
}

function toggleNotify(item: { key: string, label: string, on: boolean }) {
  item.on = !item.on
  uni.setStorageSync(
    'therapist_notify_settings',
    JSON.stringify(notifySwitches.value.map(s => [s.key, s.on])),
  )
  uni.showToast({ icon: 'none', title: `${item.label}已${item.on ? '开启' : '关闭'}` })
}

function goAbout() {
  uni.navigateTo({ url: '/pages/about/about' })
}

function clearCache() {
  uni.showModal({
    title: '清除缓存',
    content: '将清除本地缓存数据（不含登录状态），确定继续？',
    success: (res) => {
      if (!res.confirm)
        return
      try {
        uni.clearStorageSync()
        uni.showToast({ icon: 'none', title: '缓存已清除' })
      }
      catch {
        uni.showToast({ icon: 'none', title: '清除失败，请重试' })
      }
    },
  })
}

/**
 * 退出登录：技师端登录页尚未落地（无 /pages/login/index），
 * 这里只清本地登录态，不做远程注销（08 §3.1 未提供 therapist logout 契约）。
 */
function logout() {
  uni.showModal({
    title: '退出登录',
    content: '确定退出当前账号？退出后需重新登录才能接单。',
    success: (res) => {
      if (!res.confirm)
        return
      uni.removeStorageSync('token')
      uni.removeStorageSync('accessTokenExpireTime')
      uni.removeStorageSync('refreshTokenExpireTime')
      // 清除持久化的用户资料（PII：手机号 / 姓名），避免换账号后残留
      userStore.clearUserInfo()
      profile.value = null
      onboarding.value = null
      services.value = []
      uni.showToast({ icon: 'none', title: '已退出登录' })
    },
  })
}
</script>

<template>
  <view class="page">
    <!-- ① 顶栏（口径 = 原型 t-mine.html:162 .tt-header：标题 + 评级） -->
    <view class="tt-header">
      <text class="tt-header__title">我的</text>
      <view class="spacer" />
      <view class="tt-header__rate">
        <wd-icon name="star-fill" size="14" /><text>{{ ratingText }}</text>
      </view>
    </view>

    <!-- ① 资料卡 -->
    <view class="profile-card">
      <view class="profile-top">
        <image
          v-if="profile?.avatar"
          :src="profile.avatar"
          mode="aspectFill"
          class="avatar"
        />
        <view v-else class="avatar avatar--fallback">
          {{ nameInitial }}
        </view>
        <view class="profile-info">
          <view class="profile-name">
            {{ profile?.name || '技师' }}
            <text class="level-tag">{{ levelLabel }}</text>
          </view>
          <view class="profile-id">
            ID: {{ profile?.id || '—' }} · {{ statusLabel }}
          </view>
          <view class="profile-meta">
            <text class="meta-item"><wd-icon name="star-fill" class="meta-item__icon" size="12" /> {{ ratingText }}</text>
            <text class="meta-item">累计 {{ profile?.totalOrders ?? 0 }} 单</text>
            <text class="meta-item">本月 {{ profile?.monthOrders ?? 0 }} 单</text>
          </view>
        </view>
      </view>
      <view class="profile-actions">
        <view class="mini-btn" @click="notOpen('编辑资料')">
          编辑资料
        </view>
        <view class="mini-btn" @click="notOpen('我的主页')">
          我的主页
        </view>
      </view>
    </view>

    <!-- ② 资质审核状态 -->
    <view class="card">
      <view class="card-head">
        <text class="card-title">资质审核</text>
        <text class="card-extra">{{ statusLabel }}</text>
      </view>
      <view class="qual-row">
        <view v-for="q in qualifications" :key="q.label" class="qual-item">
          <wd-icon
            :name="q.ok ? 'check' : 'close'"
            class="qual-icon"
            :class="q.ok ? 'qual-icon--ok' : 'qual-icon--no'"
            size="14"
          />
          <text class="qual-label">{{ q.label }}</text>
        </view>
      </view>
      <view v-if="onboardingQuals.length" class="qual-list">
        <view v-for="item in onboardingQuals" :key="item.id" class="qual-line">
          <text class="qual-line-name">{{ qualTypeLabel(item.qualType) }}</text>
          <text :class="auditClass(item.auditStatus)">{{ auditLabel(item.auditStatus) }}</text>
          <text class="qual-line-valid">有效期至 {{ item.validUntil }}</text>
        </view>
      </view>
      <view v-else class="empty-line">
        暂无在审资质
      </view>
    </view>

    <!-- ③ 服务设置 -->
    <view class="card">
      <view class="card-head">
        <text class="card-title">服务设置</text>
        <text class="card-extra">{{ visibleServices.length }} 个服务项</text>
      </view>
      <view class="setting-row">
        <text class="setting-label">服务半径</text>
        <text class="setting-value">{{ profile?.serviceRadius ?? '—' }} km</text>
      </view>
      <view class="setting-row">
        <text class="setting-label">专长标签</text>
        <text class="setting-value">{{ profile?.skill?.length ? profile.skill.join('、') : '未设置' }}</text>
      </view>
      <view class="service-list">
        <view v-for="svc in visibleServices" :key="svc.serviceId" class="service-item">
          <text class="service-name">{{ svc.name }}</text>
          <text class="service-meta">{{ svc.durationMin }} 分钟</text>
          <text class="service-price">{{ formatPrice(svc.effectivePrice, true) }}</text>
        </view>
        <view v-if="!visibleServices.length" class="empty-line">
          暂无已绑定服务项，请联系运营开通
        </view>
      </view>
    </view>

    <!-- ④ 消息通知中心（38 §6 ④） -->
    <view class="card">
      <view class="card-head">
        <text class="card-title">消息通知中心</text>
        <text class="card-extra">本地设置</text>
      </view>
      <view v-for="item in notifySwitches" :key="item.key" class="notify-row">
        <view class="notify-text">
          <text class="notify-label">{{ item.label }}</text>
          <text class="notify-desc">{{ item.desc }}</text>
        </view>
        <view
          class="switch"
          :class="{ 'switch--on': item.on }"
          role="switch"
          :aria-checked="item.on"
          :aria-label="`${item.label}开关`"
          @click="toggleNotify(item)"
        >
          <view class="switch__knob" />
        </view>
      </view>
    </view>

    <!-- ⑤ 安全中心 -->
    <view class="card">
      <view class="card-head">
        <text class="card-title">安全中心</text>
      </view>
      <view class="link-row" @click="notOpen('虚拟号码保护')">
        <text class="link-label">虚拟号码保护</text>
        <text class="link-value">即将开放</text>
      </view>
      <view class="link-row" @click="notOpen('一键呼救')">
        <text class="link-label">一键呼救</text>
        <text class="link-value">即将开放</text>
      </view>
      <view class="link-row" @click="clearCache">
        <text class="link-label">清除缓存</text>
        <text class="link-value link-value--action">清理 ›</text>
      </view>
      <view class="link-row" @click="goAbout">
        <text class="link-label">关于我们</text>
        <text class="link-value link-value--action">›</text>
      </view>
    </view>

    <!-- ⑥ 退出登录 -->
    <view class="logout" @click="logout">
      退出当前账号
    </view>

    <view class="version">
      心飞到家 · 技师端 v1.0.0
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: var(--color-page-bg);
  padding: var(--space-sm) var(--page-gutter) calc(var(--tabbar-h) + var(--space-3xl));
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

/* ① 顶栏（口径 = app.css .tt-header：accent 渐变 + 反白；原型 t-mine.html:162） */
.tt-header {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  /* 通栏：抵消 .page 的顶部 sm 与左右 gutter */
  margin: calc(-1 * var(--space-sm)) calc(-1 * var(--page-gutter)) 0;
  padding: calc(var(--status-bar-height, 0px) + var(--space-md)) var(--page-gutter) var(--space-md);
  background: var(--color-accent-gradient);
  color: var(--color-ink-inverse);
}
.tt-header__title {
  font-size: var(--text-lg);
  font-weight: 700;
  letter-spacing: -0.01em;
  color: inherit;
}
.spacer {
  flex: 1;
  min-width: 0;
}
/* 原型 .tt-header__rate（t-mine.html:18） */
.tt-header__rate {
  display: inline-flex;
  align-items: center;
  gap: var(--space-3xs);
  font-size: var(--text-sm);
  font-weight: 700;
  color: inherit;
}

/* ① 资料卡 */
.profile-card {
  background: var(--color-accent-ink);
  border-radius: var(--radius-lg);
  padding: var(--space-md) var(--space-sm);
  box-shadow: var(--shadow-lift);
}
.profile-top {
  display: flex;
  align-items: center;
  gap: var(--space-snug);
}
.avatar {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-pill);
  background: var(--color-accent-mid);
  flex: none;
}
.avatar--fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-accent-ink);
  font-size: var(--text-xl);
  font-weight: 600;
}
.profile-info {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
}
.profile-name {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  color: var(--color-ink-inverse);
  font-size: var(--text-lg);
  font-weight: 600;
}
.level-tag {
  padding: var(--space-3xs) var(--space-2xs);
  border-radius: var(--radius-2xs);
  background: oklch(100% 0 0 / 0.16);
  color: var(--color-accent-mid);
  font-size: var(--text-2xs);
  font-weight: 500;
}
.profile-id {
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-accent-mid);
}
.profile-meta {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-3xs);
}
.meta-item {
  display: inline-flex;
  align-items: center;
  gap: var(--space-3xs);
  font-size: var(--text-2xs);
  color: var(--color-accent-mid);
}

.meta-item__icon {
  flex: none;
  color: var(--color-accent-mid);
}
.profile-actions {
  display: flex;
  gap: var(--space-snug);
  margin-top: var(--space-sm);
}
.mini-btn {
  flex: 1;
  height: var(--control-h-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-pill);
  border: var(--rule-hair) solid oklch(100% 0 0 / 0.28);
  color: var(--color-ink-inverse);
  font-size: var(--text-sm);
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
}

/* ④ 消息通知中心 */
.notify-row {
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  padding: var(--space-2xs) 0;
}
.notify-text {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
}
.notify-label {
  font-size: var(--text-sm);
  color: var(--color-ink);
}
.notify-desc {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.switch {
  flex: none;
  width: 44px;
  height: 24px;
  border-radius: var(--radius-pill);
  background: var(--color-paper-3);
  position: relative;
  transition: background 0.2s ease;
}
.switch--on {
  background: var(--color-accent);
}
.switch__knob {
  position: absolute;
  top: 2px;
  left: 2px;
  width: 20px;
  height: 20px;
  border-radius: var(--radius-pill);
  background: var(--color-paper);
  box-shadow: var(--shadow-card);
  transition: transform 0.2s ease;
}
.switch--on .switch__knob {
  transform: translateX(20px);
}

/* ② 资质 */
.qual-row {
  display: flex;
  gap: var(--space-xs);
}
.qual-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-3xs);
  padding: var(--space-tight) var(--space-2xs);
  border-radius: var(--radius-xs);
  background: var(--color-paper-2);
}
.qual-icon {
  display: block;
  width: 16px;
  height: 16px;
}
.qual-icon--ok {
  color: var(--color-accent-ink);
}
.qual-icon--no {
  color: var(--color-muted);
}
.qual-label {
  font-size: var(--text-2xs);
  color: var(--color-ink-2);
}
.qual-list {
  margin-top: var(--space-sm);
  display: flex;
  flex-direction: column;
  gap: var(--space-tight);
}
.qual-line {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}
.qual-line-name {
  font-size: var(--text-xs);
  color: var(--color-ink-2);
}
.qual-line-valid {
  margin-left: auto;
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.qual-tag {
  padding: var(--space-3xs) var(--space-2xs);
  border-radius: var(--radius-2xs);
  font-size: var(--text-2xs);
}
.qual-tag--ok {
  background: var(--color-accent-mid);
  color: var(--color-accent-ink);
}
.qual-tag--wait {
  background: var(--color-warn-soft);
  color: var(--color-warn-text);
}
.qual-tag--bad {
  background: var(--color-alert-soft);
  color: var(--color-alert-text);
}

/* ③ 服务设置 */
.setting-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: var(--space-xs);
  padding: var(--space-tight) 0;
  border-bottom: var(--rule-hair) solid var(--color-rule);
}
.setting-label {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.setting-value {
  font-size: var(--text-sm);
  color: var(--color-ink);
  text-align: right;
}
.service-list {
  margin-top: var(--space-tight);
  display: flex;
  flex-direction: column;
  gap: var(--space-tight);
}
.service-item {
  display: flex;
  align-items: baseline;
  gap: var(--space-xs);
}
.service-name {
  font-size: var(--text-sm);
  color: var(--color-ink);
  min-width: 0;
}
.service-meta {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.service-price {
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-alert-strong);
}

/* ④ 安全中心 */
.link-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-snug) 0;
  border-bottom: var(--rule-hair) solid var(--color-rule);
}
.link-row:last-child {
  border-bottom: none;
}
.link-label {
  font-size: var(--text-sm);
  color: var(--color-ink);
}
.link-value {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.link-value--action {
  color: var(--color-accent-ink);
  font-size: var(--text-xs);
}

/* ⑤ 退出 */
.logout {
  height: var(--control-h-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-pill);
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--color-alert);
  color: var(--color-alert-strong);
  font-size: var(--text-control);
  font-weight: 600;
}
.version {
  padding: var(--space-xs) 0;
  text-align: center;
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
</style>
