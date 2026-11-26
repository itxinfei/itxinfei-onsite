<script lang="ts" setup>
/**
 * 登录页 · 协议勾选行（原型 c-login.html `.agreement`：勾选圆点 + 文本 + 三个协议链接）。
 *
 * props: modelValue —— 是否勾选（v-model）
 * emits: update:modelValue、link(type) —— 点某个协议标题，由页面给提示/跳转
 * 依赖：共享 `.link` 之外本组件私有 `.agreement*`（口径 app.css .agreement）。
 */
defineOptions({ name: 'LoginAgreement' })

const agreed = defineModel<boolean>({ default: false })

const emit = defineEmits<{ link: [type: 'user' | 'privacy' | 'convention'] }>()
</script>

<template>
  <view class="agreement">
    <view
      class="agreement__check"
      :class="{ 'is-on': agreed }"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="agreed = !agreed"
    >
      <image class="icon" src="/static/proto/icons/i-60-w.svg" mode="aspectFit" />
    </view>
    <text class="agreement__text">
      我已阅读并同意
      <text class="link" @tap.stop="emit('link', 'user')">《用户协议》</text>
      <text class="link" @tap.stop="emit('link', 'privacy')">《隐私政策》</text>
      <text class="link" @tap.stop="emit('link', 'convention')">《上门按摩服务行业平台公约》</text>
      ，未注册的手机号将自动创建心飞到家账号
    </text>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/app.css（.agreement / .agreement__check / .link） */
.agreement {
  display: flex;
  gap: var(--space-2xs);
  align-items: center;
  margin-top: var(--space-md);
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-muted);
}

.agreement__check {
  display: grid;
  flex: none;
  place-items: center;
  width: 18px;
  height: 18px;
  margin-top: 3px;
  color: var(--color-ink-inverse);
  background: var(--color-kk-top);
  border-radius: 50%;

  .icon {
    width: 12px;
    height: 12px;
  }

  &.is-on {
    background: var(--color-accent);
  }
}

.agreement__text {
  flex: 1;
}

.link {
  color: var(--color-accent-deep);
  text-decoration: none;
}
</style>
