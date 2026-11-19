<script lang="ts" setup>
import { ref } from 'vue'

defineOptions({ name: 'RealnamePage' })

definePage({
  style: {
    navigationBarTitleText: '实名认证',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端实名认证
 * 1:1 复刻 docs/prototypes/c-realname.html（结构 / 文案 / 素材）
 * 样式来源：c-realname.html <style>（仅 body 底色）+ app.css 共享类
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
</script>

<template>
  <view class="app">
    <text class="visually-hidden">实名认证</text>
    <view class="page-head">
      <view class="head-row">
        <view class="head-back" @tap="say('返回上一页')">
          <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
        </view>
        <text class="head-title">实名认证</text>
      </view>
    </view>

    <view class="page-body" aria-label="实名认证">
      <view class="card stack stack--xs">
        <view class="row row--sm">
          <text class="strong">已通过实名认证</text>
          <text class="tag tag--ok">已认证</text>
        </view>
        <view class="small">
          姓名
          <text class="strong">王**</text>
          · 证件 4201**********1234
        </view>
        <view class="xs muted">实名用于合规核验与保险投保；下单前必须完成，未认证不可预约（30 §1.3）。</view>
      </view>

      <text class="sec-title">认证信息</text>
      <view class="list-group" aria-label="认证信息明细">
        <view class="list-row list-row--static">
          <text class="list-row__label">认证方式</text>
          <text class="list-row__value">人脸核验</text>
        </view>
        <view class="list-row list-row--static">
          <text class="list-row__label">认证时间</text>
          <text class="list-row__value num">2026-10-08 09:31</text>
        </view>
        <view class="list-row list-row--static">
          <text class="list-row__label">有效期</text>
          <text class="list-row__value">长期有效</text>
        </view>
      </view>

      <text class="sec-title">隐私说明</text>
      <view class="card stack stack--xs">
        <view class="small">身份证信息仅用于实名核验与保险投保，不做营销用途；存储与传输全程加密，见 19 数据分级与 26 密钥管理。</view>
        <view class="btn btn--sm btn--quiet" @tap="say('查看《个人信息处理规则》全文（M2 开放）')">
          <text>查看处理规则</text>
        </view>
      </view>
    </view>

    <view class="submit-bar">
      <view class="btn btn--quiet" @tap="say('转人工客服处理认证异常')">
        <text>联系客服</text>
      </view>
      <view class="btn btn--primary" @tap="say('重新进行人脸核验（08 user/auth/real-name）')">
        <text>重新认证</text>
      </view>
    </view>

    <view class="toast" :class="{ 'is-on': toast.visible }">
      {{ toast.text }}
    </view>
  </view>
</template>
