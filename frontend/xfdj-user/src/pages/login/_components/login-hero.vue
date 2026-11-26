<script lang="ts" setup>
/**
 * 登录页 · 顶部欢迎区（原型 c-login.html `.login-hero`：关闭钮 + Hello + 副标 + 插画）。
 *
 * emits: close —— 点右上关闭
 * 依赖：共享 `.icon`；本组件的 `.login-hero*` 为组件私有（口径 app.css .login-hero）。
 */
defineOptions({ name: 'LoginHero' })

const emit = defineEmits<{ close: [] }>()
</script>

<template>
  <header class="login-hero">
    <view
      class="login-hero__close"
      aria-label="关闭"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="emit('close')"
    >
      <image class="icon" src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" />
    </view>
    <view class="login-hero__wrap">
      <view class="login-hero__text">
        <view class="login-hero__hello">
          Hello!
        </view>
        <view class="login-hero__sub">
          欢迎来到心飞到家
        </view>
      </view>
      <image class="login-hero__art" src="/static/proto/icons/i-50.svg" mode="aspectFit" />
    </view>
  </header>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/app.css（.login-hero*）；关闭钮 36、插画 150 按原型 */
.login-hero {
  position: relative;
  /* 状态栏避让：登录页 custom 导航，hero 从屏幕顶开始 */
  padding: calc(env(safe-area-inset-top) + var(--space-xl)) var(--space-md) var(--space-2xl);
  background: var(--color-login-grad);
}

.login-hero__close {
  position: absolute;
  top: calc(env(safe-area-inset-top) + var(--space-lg));
  right: var(--space-md);
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  color: var(--color-ink);
  border-radius: 50%;

  /* 热区：36×36 → 44×44（口径同原型 app.css `.hero__close::after` inset -4px；
   * 本元素为 absolute，伪元素锚定自身，视觉零变化） */
  &::after {
    content: '';
    position: absolute;
    inset: -4px;
    border-radius: inherit;
  }

  .icon {
    width: var(--icon-md);
    height: var(--icon-md);
  }
}

.login-hero__wrap {
  display: flex;
  gap: var(--space-md);
  align-items: center;
}

.login-hero__text {
  flex: 1;
  min-width: 0;
}

.login-hero__hello {
  font-size: var(--text-display-xl);
  font-weight: 900;
  color: var(--color-ink);
  letter-spacing: -0.02em;
}

.login-hero__sub {
  margin-top: var(--space-sm);
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--color-accent-ink);
}

.login-hero__art {
  flex: none;
  width: 150px;
  height: 150px;
}
</style>
