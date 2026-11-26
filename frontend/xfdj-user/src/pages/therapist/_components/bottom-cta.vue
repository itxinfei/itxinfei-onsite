<script lang="ts" setup>
/**
 * 流内预约栏：电话 / IM（M1 置灰口径）/ 立即预约 + 起步价。
 * props：minPrice 起步价文本（如 ¥168，无服务时为空）
 * emits：phone、im、book
 */
defineProps<{ minPrice: string }>()

const emit = defineEmits<{ phone: [], im: [], book: [] }>()
</script>

<template>
  <nav class="bottom-cta rise rise--d5">
    <view class="cta-btn" @tap="emit('phone')" hover-class="press-hover" :hover-stay-time="80">
      <image class="icon" src="/static/proto/icons/i-phone.svg" mode="aspectFit" />
      电话
    </view>
    <view class="cta-btn cta-btn--disabled" @tap="emit('im')" hover-class="press-hover" :hover-stay-time="80">
      <image class="icon" src="/static/proto/icons/i-im.svg" mode="aspectFit" />
      IM
    </view>
    <view class="cta-book" @tap="emit('book')" hover-class="press-hover" :hover-stay-time="80">
      立即预约 <text class="b">{{ minPrice }}</text> 起
    </view>
  </nav>
</template>

<style lang="scss" scoped>
.bottom-cta {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-sm);
  background: var(--color-paper);
  border: 1px solid var(--color-rule);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-pin);
}

.cta-btn {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  height: var(--control-h);
  padding: 0 var(--space-sm);
  font-size: var(--text-sm);
  font-weight: 500;
  color: var(--color-ink-2);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-sm);
  transition:
    transform var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.96);
  }
}

/* 原型内联 .cta-btn svg 18×18（18 不在图标刻度，按原型 1:1 保留） */
.cta-btn .icon {
  width: 18px;
  height: 18px;
}

.cta-btn--disabled {
  cursor: not-allowed;
  opacity: 0.45;
}

.cta-book {
  display: inline-flex;
  align-items: center;
  gap: var(--space-xs);
  height: 44px; /* 原型 .cta-book 高度 44，刻度里无对应令牌（--control-h-lg=46），按原型 1:1 保留 */
  margin-left: auto;
  padding: 0 var(--space-lg);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-on-accent);
  background: var(--color-cta-grad);
  border: 0;
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-btn);
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  /* 只在按下改阴影，不改底色（原页面把 hover 写成 background-color: paper-2，
     会把主 CTA 的绿色底洗掉，是实打实的误伤） */
  &:active {
    box-shadow: var(--shadow-btn-press);
  }
}

@media (hover: hover) {
  .cta-book:hover {
    box-shadow: var(--shadow-btn);
    transform: translateY(-1px);
  }
}

/* 原型 <b> 走 app.css:9 `strong, b { font-weight: 600 }`；vue 用类 .b 不继承该 reset，显式补 600 */
.cta-book .b {
  font-family: var(--font-num);
  font-weight: 600;
}

/* 灰态（IM M1 置灰）按下不应再有缩放反馈 */
.cta-btn--disabled:active {
  transform: none;
}
</style>
