<script lang="ts" setup>
/**
 * 我的 · 资质审核卡（原型 t-mine.html「资质审核」）。
 *
 * 用途：三格认证态（实名/健康证/技能认证）+ 入驻资质逐条审核结果（通过 / 驳回 / 审核中 + 有效期）。
 * props：qualifications 三项认证态（由页面从 profile.auth* 归集）；items 入驻资质清单；
 *        statusLabel 当前审核状态文案；profileStatus / profileError 与 onboardingStatus / onboardingError 独立管理两个数据源。
 * emits：retry-profile 重试认证态；retry-onboarding 重试资质审核清单。
 * 依赖令牌：style/tokens.scss；.card / .card-head / .card-title / .card-extra / .empty-line 外观由 style/app-shell.scss 提供。
 */
import type { IQualificationItem } from '@/api/therapist/types'
import SectionState from '@/components/tech-section-state.vue'

defineProps<{
  qualifications: { label: string, ok: boolean }[]
  items: IQualificationItem[]
  statusLabel: string
  profileStatus: 'idle' | 'loading' | 'success' | 'error'
  profileError: string
  onboardingStatus: 'idle' | 'loading' | 'success' | 'error'
  onboardingError: string
}>()

const emit = defineEmits<{
  retryProfile: []
  retryOnboarding: []
}>()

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
</script>

<template>
  <view v-if="profileStatus !== 'idle' || onboardingStatus !== 'idle'" class="card">
    <view class="card-head">
      <text class="card-title">资质审核</text>
      <text v-if="profileStatus === 'success'" class="card-extra">{{ statusLabel }}</text>
    </view>
    <SectionState
      v-if="profileStatus !== 'success'"
      :status="profileStatus"
      :error="profileError"
      loading-text="认证信息加载中…"
      error-title="认证信息加载失败"
      retry-label="重试加载认证信息"
      @retry="emit('retryProfile')"
    />
    <view v-else class="qual-row">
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
    <SectionState
      v-if="onboardingStatus !== 'success'"
      :status="onboardingStatus"
      :error="onboardingError"
      loading-text="资质审核加载中…"
      error-title="资质审核加载失败"
      retry-label="重试加载资质审核"
      @retry="emit('retryOnboarding')"
    />
    <template v-else>
      <view v-if="items.length" class="qual-list">
        <view v-for="item in items" :key="item.id" class="qual-line">
          <text class="qual-line-name">{{ qualTypeLabel(item.qualType) }}</text>
          <text :class="auditClass(item.auditStatus)">{{ auditLabel(item.auditStatus) }}</text>
          <text class="qual-line-valid">有效期至 {{ item.validUntil }}</text>
        </view>
      </view>
      <view v-else class="empty-line">
        暂无在审资质
      </view>
    </template>
  </view>
</template>

<style lang="scss" scoped>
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
  width: var(--icon-sm);
  height: var(--icon-sm);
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
</style>
