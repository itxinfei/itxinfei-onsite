<script lang="ts" setup>
/**
 * 下单页「联系信息」卡：电话 / 地址 / 联系人三行，每行右侧「修改 + 尖角」。
 * props：phone 手机号；address 完整地址文本；name 联系人。
 * emits：modify(tip) —— 该行被点时上抛提示文案，由页面统一 toast（M1 地址簿编辑走地址页）。
 * 依赖令牌：--space-xs/--space-sm/--radius-2xs/--icon-sm/--control-h/--color-accent-soft。
 */
defineOptions({ name: 'ContactCard' })

defineProps<{
  phone: string
  address: string
  name: string
}>()

const emit = defineEmits<{
  (e: 'modify', tip: string): void
}>()
</script>

<template>
  <section class="section section--panel">
    <text class="section__title">联系信息</text>
    <view
      class="contact-row"
      @tap="emit('modify', '点击修改联系电话')"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      <view class="contact-row__icon">
        <image class="icon" src="/static/proto/icons/i-phone-accent.svg" mode="aspectFit" />
      </view>
      <text class="contact-row__label">电话</text>
      <text class="contact-row__value">{{ phone }}</text>
      <text class="contact-row__change">
        修改<image class="icon" src="/static/proto/icons/i-chevron-right-accent.svg" mode="aspectFit" />
      </text>
    </view>
    <view
      class="contact-row"
      @tap="emit('modify', '点击修改服务地址')"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      <view class="contact-row__icon">
        <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
      </view>
      <text class="contact-row__label">地址</text>
      <text class="contact-row__value">{{ address }}</text>
      <text class="contact-row__change">
        修改<image class="icon" src="/static/proto/icons/i-chevron-right-accent.svg" mode="aspectFit" />
      </text>
    </view>
    <view
      class="contact-row"
      @tap="emit('modify', '点击修改联系人姓名')"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      <view class="contact-row__icon">
        <image class="icon" src="/static/proto/icons/i-16-accent.svg" mode="aspectFit" />
      </view>
      <text class="contact-row__label">联系人</text>
      <text class="contact-row__value">{{ name }}</text>
      <text class="contact-row__change">
        修改<image class="icon" src="/static/proto/icons/i-chevron-right-accent.svg" mode="aspectFit" />
      </text>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.contact-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-xs) 0;
  transition:
    transform var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  & + & {
    border-top: 1px solid var(--color-rule);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.97);
  }

  /* 悬停高亮只在真有指针设备时生效，触屏不残留 */
  @media (hover: hover) {
    &:hover {
      background-color: var(--color-paper-2);
    }
  }
}

/* 行首图标底块 28px：原型 1:1（--icon-lg 24 不够装 16 图标 + 边距） */
.contact-row__icon {
  display: grid;
  flex: none;
  place-items: center;
  width: 28px;
  height: 28px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-2xs);
}

.contact-row__icon .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}

.contact-row__label {
  flex: none;
  width: 56px;
  font-size: var(--text-sm);
  color: var(--color-muted);
}

.contact-row__value {
  flex: 1;
  min-width: 0;
  font-size: var(--text-sm);
  font-weight: 500;
  color: var(--color-ink);
}

.contact-row__change {
  display: inline-flex;
  flex: none;
  align-items: center;
  gap: var(--space-3xs);
  min-height: var(--control-h);
  font-size: var(--text-xs);
  color: var(--color-accent-deep);
}

.contact-row__change .icon {
  width: 14px;
  height: 14px;
}
</style>
