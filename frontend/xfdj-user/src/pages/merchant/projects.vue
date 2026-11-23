<script lang="ts" setup>
/**
 * 心飞到家 · C 端商户全部项目
 * 1:1 复刻 docs/prototypes/c-merchant-projects.html
 * 结构：吸顶页头（返回 + 标题 + 副标题）→ 分类 chip 条（全部/SPA/推拿/足疗）
 *       → 项目横卡列表（6 条）+ 加载更多 + 空态
 * 交互：list-filter.js 同构（chips 切换 + data-cat 过滤 + 空态/加载更多显隐）
 * 数据：M1 先用原型示例数据（婉娜健康 6 个项目），后续版本接 08 接口
 */
import { computed, ref } from 'vue'
import DemoBadge from '@/components/demo-badge.vue'

defineOptions({ name: 'MerchantProjects' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '全部项目',
  },
})

interface IChip { label: string, key: string }
interface IDeal {
  name: string
  cat: string
  tag: string
  tagline: string
  price: string
  orig: string
  durText: string
  cover: string
}

const CHIPS = ref<IChip[]>([
  { label: '全部', key: 'all' },
  { label: 'SPA', key: 'spa' },
  { label: '推拿', key: 'tuina' },
  { label: '足疗', key: 'foot' },
])

const activeKey = ref<string>('all')

const list = ref<IDeal[]>([
  { name: '法式SPA', cat: 'spa', tag: 'SPA', tagline: '释放压力 舒缓疲劳', price: '498', orig: '598', durText: '120分钟', cover: '/static/proto/deals/deal-shoulder.jpg' },
  { name: '泰式SPA', cat: 'spa', tag: 'SPA', tagline: '缺乏运动 腰腿酸软', price: '398', orig: '498', durText: '120分钟', cover: '/static/proto/deals/deal-thai.jpg' },
  { name: '通络培元', cat: 'tuina', tag: '推拿', tagline: '祛湿通络 激活能量', price: '298', orig: '398', durText: '80分钟', cover: '/static/proto/deals/deal-spine.jpg' },
  { name: '中式推拿', cat: 'tuina', tag: '推拿', tagline: '放松身心 缓解疲劳', price: '218', orig: '318', durText: '60分钟', cover: '/static/proto/deals/deal-tuina.jpg' },
  { name: '肩颈舒缓', cat: 'tuina', tag: '推拿', tagline: '久坐低头 颈肩僵硬', price: '168', orig: '228', durText: '45分钟', cover: '/static/proto/deals/deal-shoulder.jpg' },
  { name: '足疗按摩', cat: 'foot', tag: '足疗', tagline: '足部反射区 疏经活络', price: '148', orig: '198', durText: '60分钟', cover: '/static/proto/deals/deal-head.jpg' },
])

const visible = computed(() =>
  activeKey.value === 'all'
    ? list.value
    : list.value.filter(d => d.cat === activeKey.value),
)

/* 空态：筛选无结果时展示；加载更多：无结果时隐藏（对齐 list-filter.js） */
const emptyVisible = computed(() => visible.value.length === 0)
const moreVisible = computed(() => visible.value.length > 0)

/* ============ 交互 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  uni.navigateBack()
}

function filter(key: string) {
  activeKey.value = key
}

function resetFilter() {
  activeKey.value = 'all'
  say('切回全部分类')
}

function go(url: string) {
  uni.navigateTo({ url })
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">全部项目</text>

    <!-- 吸顶页头 -->
    <app-page-head title="全部项目" sub="婉娜健康 · 6 个项目" mode="bar" modifier="page-head--float" back-label="返回商户详情" @back="handleBack" />

    <!-- 演示数据角标（56 计划 §5-Q3 甲：M1 无接口，展示原型示例数据） -->
    <view class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">当前展示原型示例数据，后续版本接入真实接口</text>
    </view>

    <!-- 分类筛选 -->
    <view class="chips chips--scroll" aria-label="项目分类筛选">
      <view
        v-for="c in CHIPS"
        :key="c.key"
        class="chip"
        :class="{ 'is-on': activeKey === c.key }"
        :aria-pressed="activeKey === c.key ? 'true' : 'false'"
        @tap="filter(c.key)"
      >
        {{ c.label }}
      </view>
    </view>

    <!-- 项目列表 -->
    <section class="proj-list proj-list--flush" aria-label="商户项目列表">
      <article
        v-for="d in list"
        v-show="visible.includes(d)"
        :key="d.name"
        class="proj-row"
        :data-cat="d.cat"
      >
        <view class="proj-row__cover">
          <image :src="d.cover" lazy-load mode="aspectFill" />
        </view>
        <view class="proj-row__body">
          <view class="proj-row__top">
            <text class="proj-row__name">{{ d.name }}</text>
            <text class="tag tag--brand">{{ d.tag }}</text>
          </view>
          <text class="proj-row__tagline">{{ d.tagline }}</text>
          <view class="proj-row__foot">
            <view class="proj-row__price">
              <text class="b">¥{{ d.price }}</text>
              <text class="s">¥{{ d.orig }}</text>
              <text class="dur">{{ d.durText }}</text>
            </view>
            <view class="btn btn--primary btn--sm" @tap="go('/pages/service/detail')">
              去预约
            </view>
          </view>
        </view>
      </article>

      <!-- 加载更多 -->
      <view v-show="moreVisible" class="more-loading">
        <image class="icon" src="/static/proto/icons/i-loading-muted.svg" mode="aspectFit" />
        上拉加载更多 · 已加载 {{ visible.length }} / 18 个项目
      </view>
    </section>

    <!-- 空态（筛选无结果时展示） -->
    <view v-show="emptyVisible" class="empty-state empty-state--compact">
      <image class="icon" src="/static/proto/icons/i-empty-rule.svg" mode="aspectFit" />
      <view class="empty-state__text">
        <text>该分类暂无项目</text>
        <text>看看其他分类？</text>
      </view>
      <view class="btn btn--primary" @tap="resetFilter">
        看全部项目
      </view>
    </view>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchant-projects.html <style>（页内无私有组件，
 * 项目卡 .proj-list/.proj-row 全部走共享层 app-shell.scss）。
 * 下列为 uni-app 编译适配（共享层元素选择器不匹配 uni-image / text.b）。 */

/* 原型 .proj-row__cover img（共享层写 img/image，不匹配 uni-image） */
.proj-row__cover :deep(uni-image) {
  display: block;
  width: 100%;
  height: 100%;
}

/* 原型 .proj-row__name 是 <p>（块级），vue 用 text 需补 display:block */
.proj-row__name {
  display: block;
}

/* 原型 .proj-row__price b / s / span（元素选择器），vue 用 .b/.s/.dur 承载 */
.proj-row__price .b {
  font-family: var(--font-num);
  font-size: var(--text-xl);
  font-weight: 800;
  color: var(--color-alert-cta);
}

.proj-row__price .s {
  font-size: var(--text-sm);
  color: var(--color-muted);
}

.proj-row__price .dur {
  padding-left: var(--space-xs);
  font-size: var(--text-sm);
  color: var(--color-muted);
  border-left: 1px solid var(--color-rule);
}

/* uni-app <text> 内层会渲染 <span>，共享层 `.proj-row__price span`（元素选择器）会误命中
 * 该内层 span，把 .b 压回 13px、给 .s 也加上 8px 内边距与 1px 左边框。
 * 页内把内层 span 还原为继承，视觉口径与原型一致。 */
.proj-row__price :deep(span) {
  font-size: inherit;
  padding-left: 0;
  border-left: 0;
}

/* 空态文案（原型为无类 <p> + <br>；按项目既有口径用 .empty-state__text 两行） */
.empty-state__text {
  font-size: var(--text-md);
  line-height: 1.5;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：项目列表加载即一次轻升（仅一次）。
 * 点按反馈：筛选/重置按钮、项目卡按下微缩，过渡走令牌。 */
@keyframes mp-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > .stack {
  animation: mp-rise var(--dur-long) var(--ease-out) both;
}

.btn,
.proj-row {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.97);
  }
}

.btn--primary:active {
  box-shadow: var(--shadow-btn-press);
}
</style>
