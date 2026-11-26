<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getUserInfo } from '@/api/login'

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

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

/** 08 §2.9 用户资料（有数据用真实值，无数据回退原型） */
const nickname = ref('王先生')
const genderText = ref('男')
const mobile = ref('138****0000')
const realnameText = ref('已认证')

const GENDER_MAP = ['未知', '男', '女']

const avatarText = computed(() => nickname.value.slice(0, 1))

onLoad(async () => {
  try {
    const info = await getUserInfo()
    if (!info)
      return
    if (info.nickname)
      nickname.value = info.nickname
    if (info.gender != null)
      genderText.value = GENDER_MAP[info.gender] || '未知'
    if (info.mobile)
      mobile.value = info.mobile
    // faceVerify：0未认证 1已认证（08 UserProfileResp）
    if (info.faceVerify != null)
      realnameText.value = info.faceVerify === 1 ? '已认证' : '未认证'
  }
  catch (e) {
    console.error('加载个人资料失败:', e)
  }
})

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
    <app-page-head title="个人信息">
      <template #right>
        <view class="head-action" @tap="say('资料已保存')" hover-class="press-hover" hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
          <text>保存</text>
        </view>
      </template>
    </app-page-head>

    <view class="page-body" aria-label="个人信息">
      <view class="card row row--sm">
        <text class="avatar avatar--lg">{{ avatarText }}</text>
        <view class="spacer stack">
          <text class="strong">{{ nickname }}</text>
          <text class="xs muted">头像上传即将开放</text>
        </view>
        <view class="btn btn--sm btn--quiet" @tap="say('更换头像（即将开放）')" hover-class="press-hover" hover-stay-time="80">
          <text>更换头像</text>
        </view>
      </view>

      <text class="sec-title">基本资料</text>
      <view class="card stack stack--sm">
        <view class="form-row">
          <text class="form-row__label">昵称</text>
          <input class="input" type="text" :value="nickname" :maxlength="20">
          <text class="form-row__hint">2–20 个字符，仅在本人与技师可见姓名处展示</text>
        </view>
        <view class="form-row">
          <text class="form-row__label">性别</text>
          <input class="input" type="text" :value="genderText" readonly>
        </view>
        <view class="form-row">
          <text class="form-row__label">手机号</text>
          <input class="input num" type="tel" :value="mobile" readonly>
          <text class="form-row__hint">更换手机号需原手机号验证</text>
        </view>
        <view class="form-row">
          <text class="form-row__label">常驻城市</text>
          <input class="input" type="text" value="武汉市" readonly>
          <text class="form-row__hint">城市切换即将开放，影响可预约的商户范围</text>
        </view>
      </view>

      <text class="sec-title">账号与认证</text>
      <view class="list-group" aria-label="账号与认证">
        <view class="list-row" data-page="c-realname.html" @tap="go('c-realname.html')" hover-class="press-hover" hover-stay-time="80">
          <text class="list-row__label">实名认证</text>
          <text class="list-row__value">{{ realnameText }}</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" @tap="say('继续填写非关键字段，需隐私审批')" hover-class="press-hover" hover-stay-time="80">
          <text class="list-row__label">关键资料修改</text>
          <text class="list-row__value">需审批</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="xs muted">关键资料（姓名 / 身份证 / 手机号）修改需走隐私审批；昵称、常驻城市可自助修改。</text>
    </view>

    <view class="submit-bar">
      <view class="btn btn--primary" @tap="say('保存成功')" hover-class="press-hover" hover-stay-time="80">
        <text>保存修改</text>
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：资料编辑内容加载即一次轻升（仅一次）。
 * 点按反馈：顶栏操作、保存按钮、设置行按下微缩，过渡走令牌。 */
@keyframes pf-rise {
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
  animation: pf-rise var(--dur-long) var(--ease-out) both;
}

.head-action,
.list-row,
.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.97);
  }
}

.list-row:active {
  background-color: var(--color-paper-2);
}

.btn--primary:active {
  box-shadow: var(--shadow-btn-press);
}
</style>
