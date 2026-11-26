<script lang="ts" setup>
/* 首页绿头 · 数据背书（原型 c-home.html .hero__proof：覆盖片区 / 注册用户 / 认证技师）
 * 纯展示，无交互；数字与文案沿用原型示例口径，接口接入后由父级传值。
 */
defineOptions({ name: 'HeroProof' })
</script>

<template>
  <view class="hero__proof">
    <view class="proof-pill">
      <text>已覆盖全城 </text>
      <text class="b">30+</text>
      <text> 服务片区</text>
    </view>
    <view class="proof-row">
      <text>注册用户超 </text>
      <text class="b">1.2 万人</text>
    </view>
    <view class="proof-row">
      <text>认证技师 </text>
      <text class="b">800+</text>
      <text> 位</text>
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
  color: color-mix(in oklab, var(--color-paper) 96%, transparent);
  text-shadow: 0 1px 3px color-mix(in oklab, var(--color-ink) 55%, transparent);
  white-space: nowrap;

  .b {
    font-family: var(--font-num);
    font-size: var(--text-base);
    font-weight: 800;
    color: var(--color-paper);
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
