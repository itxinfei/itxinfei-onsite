<script lang="ts" setup>
/**
 * 我的 · 资料卡（原型 t-mine.html 顶部 .profile-card）。
 *
 * 用途：头像 + 姓名 + 等级标签 + ID/状态 + 三项数据（评分 / 累计单 / 本月单）+ 两个占位按钮。
 * props：profile 技师资料；status / error 独立加载状态与真实错误；levelLabel / statusLabel / ratingText / nameInitial
 *        由页面统一算出后传入（页头与卡片共用同一口径，避免两处各写一遍映射）。
 * emits：retry 重新加载资料。
 * 依赖令牌：style/tokens.scss（间距/字号/圆角）；本组件外观全在下方 scoped 样式，不新增 :deep。
 */
import type { ITherapistProfile } from '@/api/therapist/types'
import TechAvatar from '@/components/tech-avatar.vue'
import SectionState from '@/components/tech-section-state.vue'

const props = defineProps<{
  profile: ITherapistProfile | null
  status: 'idle' | 'loading' | 'success' | 'error'
  error: string
  levelLabel: string
  statusLabel: string
  ratingText: string
  nameInitial: string
}>()

const emit = defineEmits<{
  retry: []
}>()

function notOpen(name: string) {
  uni.showToast({ icon: 'none', title: `${name} 暂未开放` })
}
</script>

<template>
  <view v-if="status !== 'idle'" class="profile-card">
    <SectionState
      v-if="status !== 'success'"
      :status="status"
      :error="error"
      loading-text="资料加载中…"
      error-title="资料加载失败"
      retry-label="重试加载技师资料"
      tone="inverse"
      @retry="emit('retry')"
    />
    <template v-else>
      <view class="profile-top">
        <TechAvatar :src="profile?.avatar" :text="nameInitial" />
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
            <text class="meta-item">累计 {{ profile?.totalOrders ?? '—' }} 单</text>
            <text class="meta-item">本月 {{ profile?.monthOrders ?? '—' }} 单</text>
          </view>
        </view>
      </view>
      <view class="profile-actions">
        <view class="mini-btn" hover-class="press-hover" :hover-stay-time="80" @click="notOpen('编辑资料')">
          编辑资料
        </view>
        <view class="mini-btn" hover-class="press-hover" :hover-stay-time="80" @click="notOpen('我的主页')">
          我的主页
        </view>
      </view>
    </template>
  </view>
</template>

<style lang="scss" scoped>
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
</style>
