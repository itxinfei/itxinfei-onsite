<script lang="ts" setup>
import { computed, ref } from 'vue'

defineOptions({ name: 'HelpPage' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '帮助中心',
  },
})

/* ============================================================
 * 心飞到家 · 帮助中心
 * 1:1 复刻 docs/prototypes/c-help.html（结构 / 文案 / 素材）
 * 交互：分类筛选（原型 list-filter.js）+ FAQ 折叠（原型 details/toggle）
 * ============================================================ */

interface IFilterChip {
  key: string
  label: string
}

interface IFaqItem {
  cat: string
  q: string
  a: string
}

function handleBack() {
  const pages = getCurrentPages()
  if (pages.length > 1) {
    uni.navigateBack()
    return
  }
  uni.switchTab({ url: '/pages/me/me' })
}

const chips: IFilterChip[] = [
  { key: 'all', label: '全部' },
  { key: 'order', label: '下单预约' },
  { key: 'pay', label: '支付退款' },
  { key: 'service', label: '服务与安全' },
  { key: 'account', label: '账号与设置' },
]

const faqs: IFaqItem[] = [
  {
    cat: 'order',
    q: '怎样预约上门服务？',
    a: '在首页或商户页选择项目，进入预约页选择技师与可约时段，填写上门地址后在收银台完成下单。可约时段与可选技师，以下单页实际展示为准。',
  },
  {
    cat: 'order',
    q: '能提前多久预约？当天能约吗？',
    a: '可约时段由预约页按技师排班实时放出，页面上显示为可选的时段即可下单。当天暂无可用时段时，页面会给出提示。',
  },
  {
    cat: 'order',
    q: '可以指定技师吗？',
    a: '项目页与技师列表都可以进入技师详情，预约页可选择技师；未指定时由平台按排班安排。',
  },
  {
    cat: 'order',
    q: '夜间时段为什么下不了单？',
    a: '夜间时段的预约受夜间服务规则约束，需先完成对应校验，具体口径以夜间规则页面的说明为准。',
  },
  {
    cat: 'pay',
    q: '支持哪些支付方式？',
    a: '以收银台当前可选的支付渠道为准。平台不会要求你在任何站外渠道转账，遇到此类要求请立即举报。',
  },
  {
    cat: 'pay',
    q: '退款多久到账？',
    a: '退款按退款申请页展示的档位与审批规则执行，可退金额与审批进度以页面实时展示为准。',
  },
  {
    cat: 'pay',
    q: '订单能取消吗？会扣费吗？',
    a: '可以在订单详情发起取消。是否产生费用、费用多少，以退款申请页的提示为准。',
  },
  {
    cat: 'service',
    q: '服务什么时候开始？需要我点「开始」吗？',
    a: '服务开始由技师侧发起，平台不设用户侧的开始入口。你只需在服务完成后，到验收双确认页确认结果。',
  },
  {
    cat: 'service',
    q: '服务过程中遇到安全问题怎么办？',
    a: '订单相关页面常驻一键报警、紧急联系人与行程分享入口。遇到人身安全风险，请优先拨打电话报警，再通过平台入口反馈。',
  },
  {
    cat: 'service',
    q: '对服务不满意怎么处理？',
    a: '可以在订单详情内发起投诉工单，处理结果会在消息中心通知；也可以在订单完成后提交评价，帮助其他用户判断。',
  },
  {
    cat: 'account',
    q: '为什么要实名认证？',
    a: '涉及上门服务与资金安全的环节，需要先完成实名认证。未完成实名认证时，相关入口不可用。',
  },
  {
    cat: 'account',
    q: '怎么修改手机号、注销账号？',
    a: '相关入口在设置页，可操作项与限制条件以设置页实际展示为准。',
  },
]

const activeFilter = ref('all')
const openIndexes = ref<number[]>([])

const visibleFaqs = computed(() =>
  activeFilter.value === 'all'
    ? faqs.map((item, index) => ({ item, index }))
    : faqs
        .map((item, index) => ({ item, index }))
        .filter(({ item }) => item.cat === activeFilter.value),
)

const emptyVisible = computed(() => visibleFaqs.value.length === 0)

function handleFilter(key: string) {
  activeFilter.value = key
}

function toggleFaq(index: number) {
  const pos = openIndexes.value.indexOf(index)
  if (pos >= 0)
    openIndexes.value.splice(pos, 1)
  else
    openIndexes.value.push(index)
}

function isOpen(index: number) {
  return openIndexes.value.includes(index)
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">帮助中心</text>

    <app-page-head title="帮助中心" mode="bar" modifier="page-head--float" back-label="返回我的" @back="handleBack" />

    <view class="chips chips--scroll" aria-label="常见问题分类">
      <view
        v-for="chip in chips"
        :key="chip.key"
        class="chip"
        :class="{ 'is-on': activeFilter === chip.key }"
        :aria-pressed="activeFilter === chip.key"
        @tap="handleFilter(chip.key)"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        <text>{{ chip.label }}</text>
      </view>
    </view>

    <view class="faq">
      <view
        v-for="{ item, index } in visibleFaqs"
        :key="index"
        class="faq__item"
        :class="{ 'is-open': isOpen(index) }"
        :data-cat="item.cat"
      >
        <view class="faq__summary" @tap="toggleFaq(index)" hover-class="press-hover" :hover-stay-time="80">
          <text>{{ item.q }}</text>
        </view>
        <view v-if="isOpen(index)" class="faq__body">
          <text>{{ item.a }}</text>
        </view>
      </view>
    </view>

    <view v-show="emptyVisible" class="empty-state empty-state--compact">
      <image class="icon" src="/static/proto/icons/i-empty-rule.svg" mode="aspectFit" />
      <text class="empty-state__text">{{ '该分类下暂无相关问题\n换个分类看看？' }}</text>
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · 帮助中心 · 口径来源 docs/prototypes/c-help.html + app.css
 * 共享类（.page-head--bar / .page-head--float / .head-back / .head-title /
 * .chips--scroll / .chip / .faq / .faq__item / .faq__body / .empty-state--compact）见全局样式。
 * summary 转 view 后补类名等价规则（全局为 .faq__item summary 元素选择器）。 */

.faq__summary {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  padding: var(--space-sm) var(--space-md);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink);
  cursor: pointer;
  list-style: none;
}

.faq__summary::after {
  content: '';
  margin-left: auto;
  flex: none;
  width: var(--space-xs);
  height: var(--space-xs);
  border-right: 1px solid var(--color-muted);
  border-bottom: 1px solid var(--color-muted);
  transform: rotate(45deg);
}

.faq__item.is-open .faq__summary::after {
  transform: rotate(-135deg);
}

/* uni-app：<text> 渲染为 uni-text，框架 white-space:pre-line 覆盖 .chip 的
 * nowrap，胶囊文字被折行、宽度缩 1.2px；显式还原 nowrap（本页面私有适配）。 */
.chip :deep(uni-text) {
  white-space: nowrap;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：FAQ 列表加载即一次轻升（仅一次）。
 * 点按反馈：分类筛选 chip、FAQ 摘要行按下微缩，过渡走令牌。 */
@keyframes hp-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.faq {
  animation: hp-rise var(--dur-long) var(--ease-out) both;
}

.chip,
.faq__summary {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.97);
  }
}

.faq__summary:active {
  background-color: var(--color-paper-2);
}
</style>
