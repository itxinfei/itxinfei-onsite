<script lang="ts" setup>
import { ref } from 'vue'

defineOptions({ name: 'ProfilePage' })

definePage({
  style: {
    navigationBarTitleText: '个人信息',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端个人信息
 * 1:1 复刻 docs/prototypes/c-profile.html（结构 / 文案 / 素材）
 * 样式来源：c-profile.html <style>（仅 body 底色）+ app.css 共享类
 * ============================================================ */

const toast = ref({ visible: false, text: '' })
let timer: ReturnType<typeof setTimeout> | undefined

function say(msg: string) {
  toast.value = { visible: true, text: msg }
  if (timer)
    clearTimeout(timer)
  timer = setTimeout(() => {
    toast.value.visible = false
  }, 1900)
}

// data-page 目标页 → 已存在 src/pages/ 的路由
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
    <text class="visually-hidden">个人信息</text>
    <view class="page-head">
      <view class="head-row">
        <view class="head-back" @tap="say('返回上一页')">
          <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
        </view>
        <text class="head-title">个人信息</text>
        <view class="head-action" @tap="say('资料已保存（08 profile）')">
          <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
          <text>保存</text>
        </view>
      </view>
    </view>

    <view class="page-body" aria-label="个人信息">
      <view class="card row row--sm">
        <text class="avatar avatar--lg">王</text>
        <view class="spacer stack">
          <text class="strong">王先生</text>
          <text class="xs muted">头像上传 M2 开放</text>
        </view>
        <view class="btn btn--sm btn--quiet" @tap="say('更换头像（M2 开放）')">
          <text>更换头像</text>
        </view>
      </view>

      <text class="sec-title">基本资料</text>
      <view class="card stack stack--sm">
        <view class="form-row">
          <text class="form-row__label">昵称</text>
          <input class="input" type="text" value="王先生" maxlength="20" />
          <text class="form-row__hint">2–20 个字符，仅在本人与技师可见姓名处展示</text>
        </view>
        <view class="form-row">
          <text class="form-row__label">性别</text>
          <input class="input" type="text" value="男" readonly />
        </view>
        <view class="form-row">
          <text class="form-row__label">手机号</text>
          <input class="input num" type="tel" value="138****0000" readonly />
          <text class="form-row__hint">更换手机号需原手机号验证（08 user/phone-change）</text>
        </view>
        <view class="form-row">
          <text class="form-row__label">常驻城市</text>
          <input class="input" type="text" value="武汉市" readonly />
          <text class="form-row__hint">城市切换 M2 开放，影响可预约的商户范围</text>
        </view>
      </view>

      <text class="sec-title">账号与认证</text>
      <view class="list-group" aria-label="账号与认证">
        <view class="list-row" data-page="c-realname.html" @tap="go('c-realname.html')">
          <text class="list-row__label">实名认证</text>
          <text class="list-row__value">已认证</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" @tap="say('继续填写非关键字段，需隐私审批（privacy/profile-edit-request）')">
          <text class="list-row__label">关键资料修改</text>
          <text class="list-row__value">需审批</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="xs muted">关键资料（姓名 / 身份证 / 手机号）修改需走隐私审批；昵称、常驻城市可自助修改。</text>
    </view>

    <view class="submit-bar">
      <view class="btn btn--primary" @tap="say('保存成功（08 profile）')">
        <text>保存修改</text>
      </view>
    </view>

    <view class="toast" :class="{ 'is-on': toast.visible }">
      {{ toast.text }}
    </view>
  </view>
</template>
