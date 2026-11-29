<script lang="ts" setup>
/**
 * 我的 —— 38 §6（资料卡 / 资质审核 / 服务设置 / 安全中心 / 退出登录）
 * 数据：08 §3.8 GET /profile + GET /services + 08 §3.2 GET /onboarding/status
 *
 * M1 边界：消息通知中心、修改密码、虚拟号保护均无 M1 契约（38 §6 为 M2 规划），
 * 统一置灰提示「暂未开放」，不发明接口。
 *
 * 组件：资料卡 / 资质审核卡 / 服务设置卡 / 消息通知中心各自独立成 SFC（13 §19.2 单页 ≤400 行），
 * 本页只保留取数与页面级动作（占位提示、清缓存、退出登录、安全中心行）。
 */
import FgTabbar from '@/tabbar/index.vue'
import type { IOnboardingStatus, ITherapistProfile, ITherapistService } from '@/api/therapist/types'
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getOnboardingStatus } from '@/api/therapist/onboarding'
import { getProfile, getServices } from '@/api/therapist/profile'
import { useSos } from '@/hooks/useSos'
import { useUserStore } from '@/stores/user'
import { asArray } from '@/utils'
import TechPageHead from '@/components/tech-page-head.vue'
import NotifyCard from './_components/notify-card.vue'
import ProfileCard from './_components/profile-card.vue'
import QualCard from './_components/qual-card.vue'
import ServiceCard from './_components/service-card.vue'

defineOptions({ name: 'TherapistMe' })

definePage({
  style: {
    // 自绘顶栏（原型 t-mine.html:162 tt-header：标题 + 评级）
    navigationStyle: 'custom',
    navigationBarTitleText: '我的',
  },
})

type SectionStatus = 'idle' | 'loading' | 'success' | 'error'

const profile = ref<ITherapistProfile | null>(null)
const onboarding = ref<IOnboardingStatus | null>(null)
const services = ref<ITherapistService[]>([])
const profileStatus = ref<SectionStatus>('loading')
const onboardingStatus = ref<SectionStatus>('loading')
const servicesStatus = ref<SectionStatus>('loading')
const profileError = ref('')
const onboardingError = ref('')
const servicesError = ref('')
let profileRequestSequence = 0
let onboardingRequestSequence = 0
let servicesRequestSequence = 0
const userStore = useUserStore()
/** 一键呼救 —— 与工作台浮动 SOS 共用 hooks/useSos（08 §5.28 sos-alert），不各写一遍 */
const { onSos } = useSos()
const AUTH_STORAGE_KEYS = new Set(['token', 'accessTokenExpireTime', 'refreshTokenExpireTime'])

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
  if (!profile.value)
    return '—'
  const score = profile.value.gradeScore
  return score === null || score === undefined ? '暂无' : Number(score).toFixed(1)
})

const nameInitial = computed(() => (profile.value?.name || '技').slice(0, 1))

/** 资质项（auth* 1 = 已认证，0 = 未认证） */
const qualifications = computed(() => [
  { label: '实名认证', ok: profile.value?.authFace === 1 },
  { label: '健康证', ok: profile.value?.authHealth === 1 },
  { label: '技能认证', ok: profile.value?.authSkill === 1 },
])

/** 入驻资质审核（onboarding.qualifications，auditStatus 0 待审 / 1 通过 / 2 驳回） */
const onboardingQuals = computed(() => asArray<IOnboardingStatus['qualifications'][number]>(onboarding.value?.qualifications))

function getErrorMessage(error: unknown, fallback: string) {
  if (typeof error === 'object' && error !== null && 'message' in error) {
    const message = (error as { message?: unknown }).message
    if (typeof message === 'string' && message.trim())
      return message.trim()
  }
  return fallback
}

async function loadProfile() {
  const requestSequence = ++profileRequestSequence
  profileStatus.value = 'loading'
  profileError.value = ''
  profile.value = null
  try {
    const result = await getProfile({ hideErrorToast: true })
    if (requestSequence !== profileRequestSequence)
      return
    profile.value = result
    profileStatus.value = 'success'
  }
  catch (error) {
    if (requestSequence !== profileRequestSequence)
      return
    profileError.value = getErrorMessage(error, '资料加载失败，请检查网络后重试')
    profileStatus.value = 'error'
  }
}

async function loadOnboarding() {
  const requestSequence = ++onboardingRequestSequence
  onboardingStatus.value = 'loading'
  onboardingError.value = ''
  onboarding.value = null
  try {
    const result = await getOnboardingStatus({ hideErrorToast: true })
    if (requestSequence !== onboardingRequestSequence)
      return
    onboarding.value = result
    onboardingStatus.value = 'success'
  }
  catch (error) {
    if (requestSequence !== onboardingRequestSequence)
      return
    onboardingError.value = getErrorMessage(error, '资质审核加载失败，请检查网络后重试')
    onboardingStatus.value = 'error'
  }
}

async function loadServices() {
  const requestSequence = ++servicesRequestSequence
  servicesStatus.value = 'loading'
  servicesError.value = ''
  services.value = []
  try {
    const result = await getServices({ hideErrorToast: true })
    if (requestSequence !== servicesRequestSequence)
      return
    services.value = asArray<ITherapistService>(result)
    servicesStatus.value = 'success'
  }
  catch (error) {
    if (requestSequence !== servicesRequestSequence)
      return
    servicesError.value = getErrorMessage(error, '服务项目加载失败，请检查网络后重试')
    servicesStatus.value = 'error'
  }
}

function loadAll() {
  void loadProfile()
  void loadOnboarding()
  void loadServices()
}

onShow(() => {
  loadAll()
})

function notOpen(name: string) {
  uni.showToast({ icon: 'none', title: `${name} 暂未开放` })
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
        const { keys } = uni.getStorageInfoSync()
        keys.forEach((key) => {
          if (!AUTH_STORAGE_KEYS.has(key))
            uni.removeStorageSync(key)
        })
        uni.showToast({ icon: 'none', title: '缓存已清除' })
      }
      catch {
        uni.showToast({ icon: 'none', title: '清除失败，请重试' })
      }
    },
  })
}

/**
 * 退出登录：只清本地登录态，不做远程注销（08 §3.1 未提供 therapist logout 契约）。
 * 同时清除持久化的用户资料（PII：手机号 / 姓名），避免换账号后残留。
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
      userStore.clearUserInfo()
      // 先使在途请求失效，再清状态，避免退出后旧响应重新写入资料或错误。
      profileRequestSequence += 1
      onboardingRequestSequence += 1
      servicesRequestSequence += 1
      profile.value = null
      onboarding.value = null
      services.value = []
      profileStatus.value = 'idle'
      onboardingStatus.value = 'idle'
      servicesStatus.value = 'idle'
      profileError.value = ''
      onboardingError.value = ''
      servicesError.value = ''
      uni.showToast({ icon: 'none', title: '已退出登录' })
    },
  })
}
</script>

<template>
  <view class="page page--inset">
    <FgTabbar />
    <!-- ① 顶栏（共享组件 TechPageHead；口径 = 原型 t-mine.html:162 .tt-header：标题 + 评级） -->
    <TechPageHead title="我的" bleed>
      <view v-if="profileStatus === 'success'" class="tt-header__rate">
        <wd-icon name="star-fill" size="14" /><text>{{ ratingText }}</text>
      </view>
    </TechPageHead>

    <!-- ① 资料卡 -->
    <ProfileCard
      :profile="profile"
      :status="profileStatus"
      :error="profileError"
      :level-label="levelLabel"
      :status-label="statusLabel"
      :rating-text="ratingText"
      :name-initial="nameInitial"
      @retry="loadProfile"
    />

    <!-- ② 资质审核状态：profile 认证态与 onboarding 审核清单分别加载、分别重试 -->
    <QualCard
      :qualifications="qualifications"
      :items="onboardingQuals"
      :status-label="statusLabel"
      :profile-status="profileStatus"
      :profile-error="profileError"
      :onboarding-status="onboardingStatus"
      :onboarding-error="onboardingError"
      @retry-profile="loadProfile"
      @retry-onboarding="loadOnboarding"
    />

    <!-- ③ 服务设置：profile 设置与 services 清单分别加载、分别重试 -->
    <ServiceCard
      :profile="profile"
      :services="services"
      :profile-status="profileStatus"
      :profile-error="profileError"
      :services-status="servicesStatus"
      :services-error="servicesError"
      @retry-profile="loadProfile"
      @retry-services="loadServices"
    />

    <!-- ④ 消息通知中心（38 §6 ④） -->
    <NotifyCard />

    <!-- ⑤ 安全中心 -->
    <view class="card">
      <view class="card-head">
        <text class="card-title">安全中心</text>
      </view>
      <view class="link-row" hover-class="press-hover" :hover-stay-time="80" @click="notOpen('虚拟号码保护')">
        <text class="link-label">虚拟号码保护</text>
        <text class="link-value">即将开放</text>
      </view>
      <view class="link-row" hover-class="press-hover" :hover-stay-time="80" @click="onSos">
        <text class="link-label">一键呼救</text>
        <text class="link-value link-value--action">立即报警 ›</text>
      </view>
      <view class="link-row" hover-class="press-hover" :hover-stay-time="80" @click="clearCache">
        <text class="link-label">清除缓存</text>
        <text class="link-value link-value--action">清理 ›</text>
      </view>
      <view class="link-row" hover-class="press-hover" :hover-stay-time="80" @click="goAbout">
        <text class="link-label">关于我们</text>
        <text class="link-value link-value--action">›</text>
      </view>
    </view>

    <!-- ⑥ 退出登录 -->
    <view class="logout" hover-class="press-hover" :hover-stay-time="80" @click="logout">
      退出当前账号
    </view>

    <view class="version">
      心飞到家 · 技师端 v1.0.0
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 页面骨架 .page--inset / 页头 .tt-header* / 卡片 .card* / 卡内空行 .empty-line 由 style/app-shell.scss 提供（AGENTS §9.1） */

/* 原型 .tt-header__rate（t-mine.html:18）：页头右侧评级，颜色继承页头反白 */
.tt-header__rate {
  display: inline-flex;
  align-items: center;
  gap: var(--space-3xs);
  font-size: var(--text-sm);
  font-weight: 700;
  color: inherit;
}

/* ⑤ 安全中心 */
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

/* ⑥ 退出 */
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
