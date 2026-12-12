<script lang="ts" setup>
/**
 * 我的 · 服务设置卡（原型 t-mine.html「服务设置」）。
 *
 * 用途：服务半径 / 专长标签两行只读设置 + 已绑定服务项清单（名称 / 时长 / 单价）。
 * props：profile 技师资料（取 serviceRadius、skill）；services 服务项全量，组件内按 isVisible=1 过滤；
 *        profileStatus / profileError 与 servicesStatus / servicesError 独立管理设置区和服务清单。
 * emits：retry-profile 重试服务设置；retry-services 重试服务项目清单。
 * 依赖令牌：style/tokens.scss；.card / .card-head / .card-title / .card-extra / .empty-line 由 style/app-shell.scss 提供。
 */
import type { ITherapistProfile, ITherapistService } from '@/api/therapist/types'
import { computed } from 'vue'
import { asArray, formatPrice } from '@/utils'
import SectionState from '@/components/tech-section-state.vue'

const props = defineProps<{
  profile: ITherapistProfile | null
  services: ITherapistService[]
  profileStatus: 'idle' | 'loading' | 'success' | 'error'
  profileError: string
  servicesStatus: 'idle' | 'loading' | 'success' | 'error'
  servicesError: string
}>()

const emit = defineEmits<{
  retryProfile: []
  retryServices: []
}>()

const visibleServices = computed(() => asArray<ITherapistService>(props.services).filter(s => s.isVisible === 1))

/** 服务名本身已带时长（如「中式推拿 60 分钟」）时不再重复展示 durationMin */
function nameHasDuration(name?: string) {
  return /\d+\s*分钟/.test(name || '')
}
</script>

<template>
  <view v-if="profileStatus !== 'idle' || servicesStatus !== 'idle'" class="card">
    <view class="card-head">
      <text class="card-title">服务设置</text>
      <text v-if="servicesStatus === 'success'" class="card-extra">{{ visibleServices.length }} 个服务项</text>
    </view>
    <SectionState
      v-if="profileStatus !== 'success'"
      :status="profileStatus"
      :error="profileError"
      loading-text="服务设置加载中…"
      error-title="服务设置加载失败"
      retry-label="重试加载服务设置"
      @retry="emit('retryProfile')"
    />
    <template v-else>
      <view class="setting-row">
        <text class="setting-label">服务半径</text>
        <text class="setting-value">{{ profile?.serviceRadius ?? '—' }} km</text>
      </view>
      <view class="setting-row">
        <text class="setting-label">专长标签</text>
        <text class="setting-value">{{ profile?.skill?.length ? profile.skill.join('、') : '未设置' }}</text>
      </view>
    </template>
    <SectionState
      v-if="servicesStatus !== 'success'"
      :status="servicesStatus"
      :error="servicesError"
      loading-text="服务项目加载中…"
      error-title="服务项目加载失败"
      retry-label="重试加载服务项目"
      @retry="emit('retryServices')"
    />
    <view v-else class="service-list">
      <view v-for="svc in visibleServices" :key="svc.serviceId" class="service-item">
        <text class="service-name">{{ svc.name }}</text>
        <text v-if="!nameHasDuration(svc.name)" class="service-meta">{{ svc.durationMin }} 分钟</text>
        <text class="service-price">{{ formatPrice(svc.effectivePrice, true) }}</text>
      </view>
      <view v-if="!visibleServices.length" class="empty-line">
        暂无已绑定服务项，请联系运营开通
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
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
</style>
