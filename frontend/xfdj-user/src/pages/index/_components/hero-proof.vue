<script lang="ts" setup>
/* 首页绿头 · 数据背书：仅展示城市接口返回的商户/技师数量，无数据时回退到产品承诺。 */
import { computed } from 'vue'

defineOptions({ name: 'HeroProof' })

const props = defineProps<{
  merchantCount?: number
  therapistCount?: number
}>()

const hasStats = computed(() => props.merchantCount !== undefined && props.therapistCount !== undefined)
</script>

<template>
  <view class="hero__proof">
    <view class="proof-pill">同城服务 · 全程可追踪</view>
    <template v-if="hasStats">
      <view class="proof-row">
        <text>已入驻商户 </text>
        <text class="b">{{ merchantCount }}</text>
        <text> 家</text>
      </view>
      <view class="proof-row">
        <text>认证技师 </text>
        <text class="b">{{ therapistCount }}</text>
        <text> 位</text>
      </view>
    </template>
    <view v-else class="proof-row">
      <text>安心 · 透明 · 可追踪</text>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.hero__proof {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 5px;
  align-items: center;
  width: 156px;
  margin: var(--geo-proof-gap) auto 0;
}

.proof-row {
  display: flex;
  gap: var(--space-3xs);
  align-items: center;
  font-size: var(--text-md);
  line-height: 1.05;
  color: var(--color-on-accent);
  white-space: nowrap;

  .b {
    font-family: var(--font-num);
    font-size: var(--text-base);
    font-weight: 800;
    color: var(--color-on-accent);
  }
}

.proof-pill {
  display: inline-flex;
  flex: none;
  gap: var(--space-3xs);
  align-items: center;
  justify-content: center;
  height: 20px;
  padding: 0 var(--space-xs);
  font-size: var(--text-2xs);
  font-weight: 700;
  color: var(--color-accent-ink);
  white-space: nowrap;
  background: var(--glass-bg-strong);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-pill);
  box-shadow: 0 2px 8px -4px color-mix(in oklab, var(--color-ink) 22%, transparent);
  -webkit-backdrop-filter: blur(var(--glass-blur));
  backdrop-filter: blur(var(--glass-blur));

  .b {
    font-family: var(--font-num);
    color: var(--color-alert-strong);
  }
}
</style>
