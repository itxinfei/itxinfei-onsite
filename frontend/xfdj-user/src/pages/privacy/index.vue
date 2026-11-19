<script lang="ts" setup>
import { ref } from 'vue'

defineOptions({ name: 'PrivacyPage' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '隐私政策',
  },
})

/* ============================================================
 * 心飞到家 · 隐私政策
 * 1:1 复刻 docs/prototypes/c-privacy.html（结构 / 文案 / 素材）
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
    <text class="visually-hidden">隐私政策</text>

    <header class="page-head page-head--bar page-head--float">
      <view class="head-back" aria-label="返回登录" @tap="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <text class="head-title">隐私政策</text>
    </header>

    <view class="doc-doc">
      <text class="doc-doc__meta doc-doc__p">生效日期 2026-11-17 · 本页为原型示意文本，正式条款以上线版本为准</text>
      <text class="doc-doc__h2">一、我们收集的信息</text>
      <text class="doc-doc__p">账号信息：手机号、登录状态、实名认证结果（证件信息由具备资质的通道校验，平台不留存完整证件影像）。</text>
      <text class="doc-doc__p">服务信息：上门地址、联系人、预约时间、项目与技师、订单与支付记录、评价与投诉内容。</text>
      <text class="doc-doc__p">设备与日志：设备型号、操作系统、网络类型、页面访问与异常日志，用于故障排查与安全风控。</text>
      <text class="doc-doc__h2">二、使用目的</text>
      <text class="doc-doc__p">用于完成预约、派单、履约、结算与售后；用于安全管理与风险识别；用于依法履行平台义务。</text>
      <text class="doc-doc__p">在去标识化处理后，用于服务质量的统计分析；不用于对你个人作出自动化决策以外的用途。</text>
      <text class="doc-doc__h2">三、共享与委托处理</text>
      <text class="doc-doc__p">为完成履约，必要的订单信息会提供给承接服务的商户与技师，仅限本次服务所需字段。</text>
      <text class="doc-doc__p">支付、短信、地图与消息推送由具备相应资质的服务商按约定处理，平台与其签署数据处理条款。</text>
      <text class="doc-doc__p">除法律法规要求或你另行授权外，不向第三方提供你的个人信息用于营销。</text>
      <text class="doc-doc__h2">四、存储与保护</text>
      <text class="doc-doc__p">个人信息存储于中华人民共和国境内。传输与存储采用加密，展示环节按最小必要原则脱敏。</text>
      <text class="doc-doc__p">保存期限不超过实现处理目的所必需的时间；超出期限的予以删除或匿名化。</text>
      <text class="doc-doc__h2">五、你的权利</text>
      <text class="doc-doc__p">你可以查询、更正个人资料，撤回授权，或在设置页注销账号。</text>
      <text class="doc-doc__p">注销后，除法律法规要求留存的交易记录外，其余个人信息将删除或匿名化。</text>
      <text class="doc-doc__h2">六、未成年人</text>
      <text class="doc-doc__p">本平台服务面向成年人。未成年人不得单独下单；如发现未成年人使用，平台将限制相关功能。</text>
      <text class="doc-doc__h2">七、联系我们</text>
      <text class="doc-doc__p">隐私相关疑问可通过消息中心的在线客服提交，我们将在收到后按流程答复。</text>
    </view>

    <view class="toast" :class="{ 'is-on': toast.visible }">
      {{ toast.text }}
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · 隐私政策 · 口径来源 docs/prototypes/c-privacy.html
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
