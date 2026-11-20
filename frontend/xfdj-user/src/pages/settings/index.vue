<script lang="ts" setup>
import { ref } from 'vue'

defineOptions({ name: 'SettingsPage' })

definePage({
  style: {
    navigationBarTitleText: '设置',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端设置
 * 1:1 复刻 docs/prototypes/c-settings.html（结构 / 文案 / 素材）
 * 样式来源：c-settings.html <style>（仅 body 底色）+ app.css 共享类
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

// data-page 目标页 → 已存在 src/pages/ 的路由；其余按原型占位提示
const PAGE_MAP: Record<string, string> = {
  'c-realname.html': '/pages/realname/index',
}

function go(page: string) {
  const url = PAGE_MAP[page]
  if (url) {
    uni.navigateTo({ url })
    return
  }
  say('页面开发中')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">设置</text>
    <app-page-head title="设置" back-label="" @back="say('返回上一页')" />

    <view class="page-body" aria-label="设置项">
      <text class="sec-title">账号与安全</text>
      <view class="list-group" aria-label="账号与安全设置">
        <view class="list-row" @tap="say('更换手机号需原手机号验证（M2 开放）')">
          <text class="list-row__label">手机号</text>
          <text class="list-row__value num">138****0000</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" data-page="c-realname.html" @tap="go('c-realname.html')">
          <text class="list-row__label">实名认证</text>
          <text class="list-row__value">已认证</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" @tap="say('微信已绑定，可用于快捷登录')">
          <text class="list-row__label">微信绑定</text>
          <text class="list-row__value">已绑定</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" @tap="say('设置登录密码（M2 开放）')">
          <text class="list-row__label">登录密码</text>
          <text class="list-row__value">未设置</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="sec-title">通知与通用</text>
      <view class="list-group" aria-label="通知与通用设置">
        <view class="list-row" @tap="say('消息通知已开启（订阅消息通道）')">
          <text class="list-row__label">消息通知</text>
          <text class="list-row__value">已开启</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" @tap="say('已清理 12.4 MB 本地缓存')">
          <text class="list-row__label">清除缓存</text>
          <text class="list-row__value num">12.4 MB</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" @tap="say('心飞到家 v1.0.0（M1 原型版本）')">
          <text class="list-row__label">关于我们</text>
          <text class="list-row__value">v1.0.0</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="sec-title">隐私与数据</text>
      <view class="list-group" aria-label="隐私与数据设置">
        <view class="list-row" @tap="say('个人信息副本导出（privacy/data-export），7 日内出链接')">
          <text class="list-row__label">个人信息副本</text>
          <text class="list-row__value">导出</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" @tap="say('撤回授权同意（privacy/consent-revoke），撤回后部分功能不可用')">
          <text class="list-row__label">撤回授权同意</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row list-row--alert" @tap="say('注销账号（privacy/account-deactivate）需二次确认，注销后数据不可恢复')">
          <text class="list-row__label">注销账号</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="xs muted center">心飞到家 v1.0.0 · M1 原型</text>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：设置内容加载即一次轻升（仅一次）。
 * 点按反馈：设置行按下微缩 + 底色过渡，过渡走令牌。 */
@keyframes st-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-body {
  animation: st-rise var(--dur-long) var(--ease-out) both;
}

.list-row {
  transition: background-color var(--dur-micro) var(--ease-out),
    transform var(--dur-micro) var(--ease-out);

  &:active {
    background-color: var(--color-paper-2);
    transform: scale(0.99);
  }
}
</style>
