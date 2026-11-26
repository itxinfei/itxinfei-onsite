<script lang="ts" setup>
/**
 * 我的 · 服务保障背书（4 项保障，图标 + 名称 + 说明）。
 * props：无
 * emits：无（纯展示）
 */
const ITEMS = [
  { icon: '/static/proto/icons/i-guarantee-price-muted.svg', title: '价格透明', desc: '全程无额外收费' },
  { icon: '/static/proto/icons/i-guarantee-insurance-muted.svg', title: '服务保险', desc: '中国人保财险承保' },
  { icon: '/static/proto/icons/i-guarantee-protect-muted.svg', title: '消费保护', desc: '企业消费维权站' },
  { icon: '/static/proto/icons/i-heart-muted.svg', title: '售后保障', desc: '24小时在线客服' },
]
</script>

<template>
  <section class="mine-note rise rise--d6" aria-label="服务保障">
    <view class="guarantee__head">
      你的服务 我来保障
    </view>
    <view class="guarantee-grid">
      <view v-for="it in ITEMS" :key="it.title" class="guarantee-item">
        <image class="icon" :src="it.icon" mode="aspectFit" />
        <b>{{ it.title }}</b>
        <span>{{ it.desc }}</span>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.mine-note {
  margin: var(--space-sm) var(--page-gutter) 0;
  text-align: center;
}

.guarantee__head {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-muted);

  &::before,
  &::after {
    content: '';
    width: 32px;
    height: 1px;
    background: var(--color-rule-strong);
  }
}

.guarantee-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-2xs);
  margin-top: var(--space-xs);
}

.guarantee-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0;

  .icon {
    width: 18px; /* 原型保障图标 18×18，1:1 保留 */
    height: 18px;
    color: var(--color-muted);
  }

  b {
    font-size: var(--text-xs);
    font-weight: 600;
    color: var(--color-ink-2);
  }

  span {
    font-size: var(--text-2xs);
    letter-spacing: -0.04em;
    color: var(--color-muted);
    white-space: nowrap;
  }
}
</style>
