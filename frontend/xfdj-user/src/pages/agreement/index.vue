<script lang="ts" setup>
import { ref } from 'vue'

defineOptions({ name: 'AgreementPage' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '用户服务协议',
  },
})

/* ============================================================
 * 心飞到家 · 用户服务协议
 * 1:1 复刻 docs/prototypes/c-agreement.html（结构 / 文案 / 素材）
 * 共享类（.app / .page-head--bar / .page-head--float / .head-back / .head-title /
 *        .doc-doc / .doc-doc__meta / .toast）见全局样式。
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
    <text class="visually-hidden">用户服务协议</text>

    <header class="page-head page-head--bar page-head--float">
      <view class="head-back" aria-label="返回登录" @tap="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <text class="head-title">用户服务协议</text>
    </header>

    <view class="doc-doc">
      <text class="doc-doc__meta doc-doc__p">生效日期 2026-11-17 · 本页为原型示意文本，正式条款以上线版本为准</text>
      <text class="doc-doc__h2">一、协议范围</text>
      <text class="doc-doc__p">本协议是你（以下简称「用户」）与心飞到家平台之间的服务约定，适用于从浏览商户与项目、预约下单、支付、履约、验收、评价到售后处理的完整链路。</text>
      <text class="doc-doc__p">你在勾选同意并完成下单，即视为已阅读并接受本协议全部条款。若你不接受，请停止使用相关服务。</text>
      <text class="doc-doc__h2">二、账号与实名</text>
      <text class="doc-doc__p">平台以手机号验证码方式登录，未注册的手机号将自动创建账号。账号仅限本人使用，不得出借、转让或代他人下单。</text>
      <text class="doc-doc__p">涉及上门服务与资金安全的环节，需先完成实名认证；未完成实名认证时相关入口不可用。</text>
      <text class="doc-doc__h2">三、服务预约</text>
      <text class="doc-doc__p">项目名称、服务时长、价格、可选技师、可约时间与上门地址，以下单页实际展示为准；价格构成在收银台分项列示。</text>
      <text class="doc-doc__p">夜间时段的预约受夜间服务规则约束，具体校验口径以夜间规则页面说明为准。</text>
      <text class="doc-doc__h2">四、费用与支付</text>
      <text class="doc-doc__p">订单应付金额以收银台结算页展示为准，出行费与服务费分别列示，不以站外沟通的报价为准。</text>
      <text class="doc-doc__p">支付方式以页面当前可选渠道为准。平台不要求你在任何站外渠道转账，遇此类要求请立即举报。</text>
      <text class="doc-doc__h2">五、履约与验收</text>
      <text class="doc-doc__p">服务开始与完成由技师侧发起，平台不设自动推进。服务完成后，你在验收双确认页面确认结果。</text>
      <text class="doc-doc__p">对服务过程有异议的，可在订单详情内发起投诉工单，由客服介入处理。</text>
      <text class="doc-doc__h2">六、变更、取消与退款</text>
      <text class="doc-doc__p">订单的取消与退款按退款申请页展示的档位与审批规则执行，可退金额与审批进度以页面实时展示为准。</text>
      <text class="doc-doc__p">因用户原因导致的取消，可能产生相应费用，具体以退款申请页的提示为准。</text>
      <text class="doc-doc__h2">七、评价与投诉</text>
      <text class="doc-doc__p">评价在订单完成后提交，内容需真实、与本次服务相关，不得包含辱骂、隐私信息或广告。</text>
      <text class="doc-doc__p">投诉进入客服工单流程，处理结果在消息中心通知。</text>
      <text class="doc-doc__h2">八、用户义务</text>
      <text class="doc-doc__p">不得要求技师提供约定范围之外的服务，不得在服务过程中实施骚扰、辱骂、拍摄传播等行为。</text>
      <text class="doc-doc__p">应如实提供上门地址与联系信息；因地址错误、联系不上导致的履约失败，按平台规则处理。</text>
      <text class="doc-doc__h2">九、安全保障</text>
      <text class="doc-doc__p">订单进行中，一键报警、紧急联系人、行程分享入口常驻于订单相关页面。</text>
      <text class="doc-doc__p">遇到人身安全风险，请优先拨打电话报警，再通过平台入口反馈。</text>
      <text class="doc-doc__h2">十、协议变更与争议解决</text>
      <text class="doc-doc__p">平台可根据法律法规与业务调整修订本协议，修订后在页面公告，继续使用即视为接受。</text>
      <text class="doc-doc__p">因本协议产生的争议，双方应友好协商；协商不成的，按中华人民共和国法律在有管辖权的人民法院解决。</text>
    </view>

    <view class="toast" :class="{ 'is-on': toast.visible }">
      {{ toast.text }}
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · 用户服务协议 · 口径来源 docs/prototypes/c-agreement.html
 * 页内零自有样式（原型 <style> 仅 body 背景）；h2 / p 在 vue 侧转为 text 后
 * 补类名等价规则（全局 .doc-doc h2 / .doc-doc p 是元素选择器，不匹配 text）。 */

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
