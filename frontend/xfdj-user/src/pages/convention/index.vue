<script lang="ts" setup>
import { ref } from 'vue'

defineOptions({ name: 'ConventionPage' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '平台公约',
  },
})

/* ============================================================
 * 心飞到家 · 平台公约
 * 1:1 复刻 docs/prototypes/c-convention.html（结构 / 文案 / 素材）
 * ============================================================ */

const toast = ref({ visible: false, text: '' })
let toastTimer: ReturnType<typeof setTimeout> | undefined

function say(text: string) {
  toast.value = { visible: true, text }
  if (toastTimer)
    clearTimeout(toastTimer)
  toastTimer = setTimeout(() => {
    toast.value.visible = false
  }, 1900)
}

function handleBack() {
  // 原型 data-page="c-login.html"：目标页存在 → uni.navigateTo
  uni.navigateTo({ url: '/pages/login/index' })
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">平台公约</text>

    <header class="page-head page-head--bar page-head--float">
      <view class="head-back" aria-label="返回登录" @tap="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <text class="head-title">平台公约</text>
    </header>

    <view class="doc-doc">
      <text class="doc-doc__meta doc-doc__p">生效日期 2026-11-17 · 本页为原型示意文本，正式条款以上线版本为准</text>
      <text class="doc-doc__h2">一、平台定位</text>
      <text class="doc-doc__p">心飞到家是连接用户与商户、技师的到家服务预约平台，服务由具备资质的商户与技师实际提供。</text>
      <text class="doc-doc__p">平台负责信息展示、订单撮合、支付结算与售后协调，不替代商户与技师的服务主体责任。</text>
      <text class="doc-doc__h2">二、商户与技师义务</text>
      <text class="doc-doc__p">如实公示资质、服务项目、时长与价格，不得以低价引流后在服务中加价。</text>
      <text class="doc-doc__p">按约定时间上门，服务过程中不推销、不诱导脱离平台交易、不索要额外费用。</text>
      <text class="doc-doc__p">保护用户隐私：不拍摄、不传播用户住址、环境与个人信息。</text>
      <text class="doc-doc__h2">三、用户文明规范</text>
      <text class="doc-doc__p">尊重服务人员，沟通文明；对服务有异议时通过平台渠道反馈，不采取辱骂、威胁等方式。</text>
      <text class="doc-doc__p">按约定提供上门条件；因客观条件无法履约的，及时在订单内申请变更或取消。</text>
      <text class="doc-doc__h2">四、禁止行为</text>
      <text class="doc-doc__p">禁止私下交易与站外转账；禁止以任何方式绕过平台下单、支付或评价。</text>
      <text class="doc-doc__p">禁止要求技师提供约定之外的服务；禁止在服务场所实施违法违规行为。</text>
      <text class="doc-doc__p">禁止拍摄、录制并传播服务过程与他人隐私内容。</text>
      <text class="doc-doc__h2">五、违规处置</text>
      <text class="doc-doc__p">对违规商户与技师，视情节采取提醒、限制接单、暂停结算、清退等措施。</text>
      <text class="doc-doc__p">对违规用户，视情节采取警告、限制下单、封禁账号等措施；涉嫌违法的，移交主管部门。</text>
      <text class="doc-doc__h2">六、举报渠道</text>
      <text class="doc-doc__p">可通过订单详情内的投诉入口、消息中心在线客服或页面公示的举报入口提交，平台按流程核实处理。</text>
    </view>

    <view class="toast" :class="{ 'is-on': toast.visible }">
      {{ toast.text }}
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · 平台公约 · 口径来源 docs/prototypes/c-convention.html
 * 页内零自有样式；h2 / p 转 text 后补类名等价规则。 */

.doc-doc__meta {
  display: block;
}

.doc-doc__h2 {
  display: block;
  margin-top: var(--space-lg);
  font-size: var(--text-lg);
  /* 原型 h2 走 base.css 标题行高（normal=1.18），text 不继承，显式补齐 */
  line-height: var(--leading-tight);
  font-weight: 800;
  color: var(--color-ink);
}

.doc-doc__h2:first-child {
  margin-top: 0;
}

.doc-doc__p {
  display: block;
  margin-top: var(--space-sm);
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}
</style>
