<script lang="ts" setup>
/**
 * 技师实时位置图（M1 静态原型口径：固定示意图，真实定位后续接入）。
 * props：无
 * emits：refresh 刷新位置、route 查看路线（当前均由页面给提示）
 */
const emit = defineEmits<{ refresh: [], route: [] }>()
</script>

<template>
  <view class="map-card rise rise--d2" aria-label="技师实时位置">
    <view class="map-canvas">
      <svg viewBox="0 0 320 200" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
        <defs>
          <pattern id="mapGrid" width="26" height="26" patternUnits="userSpaceOnUse">
            <path d="M26 0H0V26" fill="none" stroke="oklch(88% 0.02 150 / 0.5)" stroke-width="1" />
          </pattern>
        </defs>
        <rect width="320" height="200" fill="url(#mapGrid)" />
        <rect x="20" y="30" width="90" height="56" rx="6" fill="var(--color-rule-strong)" />
        <rect x="130" y="24" width="70" height="66" rx="6" fill="var(--color-rule)" />
        <rect x="220" y="40" width="86" height="50" rx="6" fill="var(--color-rule-strong)" />
        <rect x="30" y="120" width="80" height="60" rx="6" fill="var(--color-rule)" />
        <rect x="140" y="112" width="66" height="70" rx="6" fill="var(--color-rule-strong)" />
        <path d="M0 100 H320 M150 0 V200" stroke="var(--color-paper)" stroke-width="10" stroke-linecap="round" />
        <path d="M180 60 C 200 80, 160 95, 180 130" fill="none" stroke="var(--color-accent)" stroke-width="3" stroke-dasharray="6 5" stroke-linecap="round" />
        <circle cx="180" cy="130" r="7" fill="var(--color-icon-blue)" />
        <circle cx="180" cy="130" r="12" fill="color-mix(in oklab, var(--color-icon-blue) 22%, transparent)" />
        <circle cx="180" cy="60" r="7" fill="var(--color-accent)" />
        <circle cx="180" cy="60" r="12" fill="color-mix(in oklab, var(--color-accent) 28%, transparent)" />
      </svg>
      <view class="map-overlay">
        <!-- 用 view 而非 text：uni-text 编译后内部会多一层匿名 span 包裹，
             破坏 inline-flex 的子项排列（pill 会被压扁折行） -->
        <view class="map-pill">
          <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />距您<text class="b">0.5 km</text>
        </view>
        <view class="map-pill">
          预计 <text class="b">12 min</text> 后到达
        </view>
      </view>
    </view>
    <view class="map-foot">
      <view class="btn btn--quiet" @tap="emit('refresh')" hover-class="press-hover" :hover-stay-time="80">
        刷新位置
      </view>
      <view class="btn btn--quiet" @tap="emit('route')" hover-class="press-hover" :hover-stay-time="80">
        查看路线
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.map-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  overflow: hidden;
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.map-canvas {
  position: relative;
  height: 200px;
  background: var(--color-hero-bg);
}

.map-canvas > svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.map-overlay {
  position: absolute;
  right: var(--space-sm);
  bottom: var(--space-sm);
  left: var(--space-sm);
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
}

.map-pill {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  align-self: flex-start;
  padding: var(--space-3xs) var(--space-sm);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-ink);
  background: var(--glass-bg-strong);
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-card);
  backdrop-filter: blur(var(--glass-blur));
}

.map-pill .icon {
  width: 12px;
  height: 12px;
}

.map-pill .b {
  display: block;
  font-family: var(--font-num);
  color: var(--color-accent-ink);
}

.map-foot {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--space-md);
  border-top: 1px solid var(--color-rule);
}

.map-foot .btn {
  flex: 1;
  min-width: 0;
}
</style>
