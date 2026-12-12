<script lang="ts" setup>
/* 首页分类双栏：保健调理入口 + 心飞公益（自 pages/index/index.vue 拆出，2026-11-26 第 199 批）
 * emits: more / public —— 两个卡片的跳转/提示由页面决定
 */
defineOptions({ name: 'IndexCatSplit' })

const emit = defineEmits<{ more: []; public: [] }>()

const catPeople = [
  { label: '保健', img: '/static/proto/avatars/tech-senior.jpg' },
  { label: '调理', img: '/static/proto/avatars/tech-care.jpg' },
]
</script>

<template>
<view class="cat-grid">
  <button class="cat-card cat-card--green" hover-class="press-hover" :hover-stay-time="80" @tap="emit('more')">
    <view class="cat-card__head">
      <text class="h2">保健调理</text>
      <text class="cat-card__more">全部 ›</text>
    </view>
    <view class="cat-card__people">
      <view v-for="p in catPeople" :key="p.label" class="cat-person">
        <image :src="p.img" mode="aspectFill" />
        <text class="i">{{ p.label }}</text>
      </view>
    </view>
  </button>
  <button class="cat-card cat-card--pink" hover-class="press-hover" :hover-stay-time="80" @tap="emit('public')">
    <view class="cat-card__head">
      <text class="h2">心飞公益</text>
    </view>
    <view class="p">
      <text>情系心飞</text>
      <text>爱在行动</text>
    </view>
    <text class="cat-card__cta">前往查看 ›</text>
    <image class="cat-card__img" src="/static/proto/public/public-girl-wide.jpg" mode="aspectFill" />
  </button>
</view>
</template>

<style lang="scss" scoped>
/* ============ 分类双栏卡 ============ */
.cat-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-sm);
  padding: 0 var(--page-gutter);
  margin-top: var(--geo-section-gap);
}

.cat-card {
  position: relative;
  width: 100%;
  min-width: 0;
  height: var(--geo-cat-card-h);
  padding: 9px 11px var(--space-xs);
  overflow: hidden;
  font: inherit;
  text-align: left;
  color: inherit;
  background: transparent;
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);

  &--green {
    background: var(--color-cat-green);
  }

  &--pink {
    background: var(--color-cat-pink);
  }

  .h2 {
    position: relative;
    z-index: 2;
    font-family: var(--font-display);
    font-size: var(--text-base);
    /* 行高走全局 .h2（--leading-tight），原型 16×1.18=18.88 */
    font-weight: 800;
    color: var(--color-ink-deep);
  }
}

.cat-card__head {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: var(--space-tight);
}

.cat-card__more {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-accent-ink);
  white-space: nowrap;
}

.cat-card__people {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-xs);
}

.cat-person {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);

  image {
    width: 100%;
    height: 46px;
    border: 1px solid var(--avatar-ring);
    border-radius: var(--radius-xs);
  }

  .i {
    font-size: var(--text-sm);
    color: var(--color-ink);
  }
}

.cat-card .p {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  margin-top: var(--space-tight);
  font-size: var(--text-sm);
  line-height: 1.4;
  color: var(--color-ink-2);
}

.cat-card__cta {
  position: relative;
  z-index: 2;
  display: inline-flex;
  align-items: center;
  padding: 5px var(--space-sm);
  margin-top: 7px;
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-paper);
  background: var(--color-alert);
  border-radius: var(--radius-pill);
}

.cat-card__img {
  position: absolute;
  inset: 0;
  z-index: 0;
  width: 100%;
  height: 100%;
}

/* 第二块错峰 50ms（idx-rise 定义在全局 style/app-shell.scss） */
.cat-grid {
  animation: idx-rise var(--dur-long) var(--ease-out) both;
  animation-delay: 50ms;
}

/* 分类卡（首页私有组件）：悬停抬升只在有指针悬停能力的设备，触摸端不做，
   否则 tap 完会留在浮起态。 */
.cat-card {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  @media (hover: hover) {
    &:hover {
      transform: translateY(-2px);
      box-shadow: var(--shadow-lift);
    }
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.98);
    box-shadow: var(--shadow-lift);
  }
}

@media (prefers-reduced-motion: reduce) {
  /* 入场动效一律取消（系统开了「减弱动态效果」不该有位移） */
  .gift,
  .deal-section {
    animation: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cat-grid {
    animation: none;
  }

  .cat-card:active,
  .cat-card:hover {
    transform: none;
  }
}
</style>
