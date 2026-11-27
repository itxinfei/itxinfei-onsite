<script lang="ts" setup>
/* 首页绿头 · 服务金刚（原型 c-home.html .hero__kk：4 个玻璃卡片入口）
 * props: 无；emits: pick —— 每项都出「后续版本」提示，由父级统一给
 * 说明：磨砂玻璃底 + 上/左/右 1px 激光边框，底部由绿头弧线裁断（Mask 实现）。
 */
defineOptions({ name: 'HeroKk' })

const emit = defineEmits<{ pick: [] }>()

const kkItems = [
  { name: '心飞骏卡', icon: '/static/proto/icons/kk-card-w.svg' },
  { name: '商户入驻', icon: '/static/proto/icons/kk-merchant-w.svg' },
  { name: '收藏商户', icon: '/static/proto/icons/kk-fav-w.svg' },
  { name: '我浏览过', icon: '/static/proto/icons/kk-history-w.svg' },
]
</script>

<template>
  <view class="hero__kk">
    <button
      v-for="item in kkItems"
      :key="item.name"
      class="hkk hkk--soon"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="emit('pick')"
    >
      <image class="hkk__icon" :src="item.icon" mode="aspectFit" />
      <text class="hkk__name">{{ item.name }}</text>
    </button>
  </view>
</template>

<style lang="scss" scoped>
/* 苹果式磨砂玻璃卡片嵌于绿头下缘，对齐心飞真机/原型 c-home.html */
.hero__kk {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0;
  padding: 7px 7px 6px;
  margin: var(--space-tight) 0 0;
  background: var(--color-hero-glass);
  border-radius: 10px 10px 0 0;
  box-shadow: 0 6px 14px var(--color-hero-shadow);
  -webkit-backdrop-filter: blur(var(--glass-blur)) saturate(1.15);
  backdrop-filter: blur(var(--glass-blur)) saturate(1.15);

  /* 上 + 左 + 右 1px 边框：圆角色条沿 10px 圆角连续，底部由绿头弧线裁断。
   * #000 在这里只是 mask 的 alpha 占位（不产生可见颜色），不是色值，审计时不计裸色。 */
  &::before {
    content: '';
    position: absolute;
    inset: 0;
    z-index: 3;
    padding: 1px 1px 0;
    background: var(--color-hero-edge);
    border-radius: 10px 10px 0 0;
    -webkit-mask:
      linear-gradient(#000 0 0) content-box,
      linear-gradient(#000 0 0);
    -webkit-mask-composite: xor;
    mask:
      linear-gradient(#000 0 0) content-box,
      linear-gradient(#000 0 0);
    mask-composite: exclude;
    pointer-events: none;
  }
}

.hkk {
  display: flex;
  flex-direction: column;
  gap: var(--space-tight);
  align-items: center;
  min-width: 0;
  min-height: var(--control-h-touch);
  padding: 1px 6px;
  font: inherit;
  text-align: center;
  color: inherit;
  background: transparent;
  border: 0;

  .hkk__icon {
    width: 28px;
    height: 28px;
  }

  .hkk__name {
    font-size: var(--text-xs);
    line-height: 1;
    white-space: nowrap;
  }

  &:focus-visible {
    outline: 2px solid var(--color-on-accent);
    outline-offset: -2px;
  }
}
</style>
