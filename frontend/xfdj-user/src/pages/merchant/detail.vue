<script lang="ts" setup>
/**
 * 心飞到家 · C 端商户详情
 * 1:1 复刻 docs/prototypes/c-merchant-detail.html
 * 结构：吸顶导航 → 门店封面大图 → 资料主卡（叠压）→ 资料网格 → 简介 → 服务保障
 *       → 项目 Tab → 推荐项目横卡（2 条）+ 查看全部
 * 数据：M1 先用原型示例数据（婉娜健康），后续版本接 08 接口
 * 拆分：封面（含吸顶）、资料卡、简介+保障各自成组件（13 §19.2 页面 ≤400 行）
 */
import { onMounted, ref } from 'vue'
import { onPageScroll } from '@dcloudio/uni-app'
import DealCard from '@/components/deal-card.vue'
import MerchantIntro from './_components/merchant-intro.vue'
import ProfileCard from './_components/profile-card.vue'
import ShopCover from './_components/shop-cover.vue'

defineOptions({ name: 'MerchantDetail' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '商户详情',
  },
})

interface IDeal {
  name: string
  tag: string
  tagline: string
  price: string
  orig: string
  durText: string
  cover: string
}
interface IFact { label: string, value: string }

const navOn = ref(false)

const facts = ref<IFact[]>([
  { label: '综合评分', value: '4.8' },
  { label: '入驻', value: '2026-05' },
  { label: '营业时间', value: '09:00-23:00' },
  { label: '所在区域', value: '洪山区' },
  { label: '门店类型', value: '企业' },
  { label: '资质认证', value: '齐全' },
])

const deals = ref<IDeal[]>([
  {
    name: '法式SPA',
    tag: '保健',
    tagline: '释放压力 舒缓疲劳',
    price: '498',
    orig: '598',
    durText: '120分钟',
    cover: '/static/proto/deals/deal-shoulder.jpg',
  },
  {
    name: '泰式SPA',
    tag: '保健',
    tagline: '缺乏运动 腰腿酸软',
    price: '398',
    orig: '498',
    durText: '120分钟',
    cover: '/static/proto/deals/deal-thai.jpg',
  },
])

/* ============ 交互 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  uni.navigateBack()
}

function go(url: string) {
  uni.navigateTo({ url })
}

/** 背景图滚出视口后显示吸顶导航（原型：hero 高度 − 导航高度 40） */
let threshold = 0
function setCoverH(h: number) {
  threshold = h - 40
}
onPageScroll((e) => {
  navOn.value = e.scrollTop > threshold
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">商户详情</text>

    <!-- 上滑吸顶导航（原型 .detail-nav；必须挂在页面根上，sticky 的范围才是整页） -->
    <view class="detail-nav" :class="{ 'is-on': navOn }">
      <view class="head-back" hover-class="press-hover" :hover-stay-time="80" @tap="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <text class="detail-nav__name">婉娜</text>
      <view class="detail-nav__fav" hover-class="press-hover" :hover-stay-time="80" @tap="say('收藏在后续版本接入')">
        收藏
      </view>
    </view>

    <!-- 门店封面大图 -->
    <ShopCover
      date="2026.10.01上传"
      @cover-h="setCoverH"
      @back="handleBack"
      @feed="go('/pages/merchant/feed')"
    />

    <!-- 资料主卡 + 资料网格 -->
    <ProfileCard
      class="rise"
      name="婉娜"
      shop-name="婉娜健康"
      city="武汉市"
      orders="153"
      favs="106"
      distance="386m"
      badge="优"
      eta="14:00"
      :facts="facts"
      @fav="say('收藏在后续版本接入')"
    />

    <!-- 简介 + 服务保障 -->
    <MerchantIntro
      class="rise rise--d1"
      bio="我是高级技师从事按摩行业多年，擅长法式降压舒缓.推拿精油按摩、欢迎下单。"
    />

    <!-- 项目 Tab -->
    <nav class="proj-tabs rise rise--d2" role="tablist" aria-label="商户内容">
      <view class="proj-tab is-on" hover-class="press-hover" :hover-stay-time="80" @tap="say('当前选中：推荐项目')">
        推荐项目
      </view>
      <view class="proj-tab" hover-class="press-hover" :hover-stay-time="80" @tap="go('/pages/merchant/projects')">
        全部项目
      </view>
      <view class="proj-tab" hover-class="press-hover" :hover-stay-time="80" @tap="go('/pages/merchant/reviews')">
        用户评价
      </view>
      <view class="proj-tab" hover-class="press-hover" :hover-stay-time="80" @tap="go('/pages/merchant/feed')">
        商户动态
      </view>
    </nav>

    <!-- 推荐项目 -->
    <section class="proj-list proj-list--tabbed" aria-label="推荐项目">
      <DealCard
        v-for="d in deals"
        :key="d.name"
        :deal="d"
        lazy
      >
        <template #actions>
          <view class="btn btn--primary btn--sm" hover-class="press-hover" :hover-stay-time="80" @tap="go('/pages/service/detail')">
            去预约
          </view>
        </template>
      </DealCard>

      <nav class="proj-more" aria-label="查看更多项目">
        <view class="proj-more__link link-more" hover-class="press-hover" :hover-stay-time="80" @tap="go('/pages/merchant/projects')">
          查看全部项目 ›
        </view>
      </nav>
    </section>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchant-detail.html <style>
 * 封面 / 资料卡 / 简介+保障 的样式已随组件搬走，本页只留吸顶导航、项目 Tab、推荐横卡适配与查看全部 */

/* ============ 吸顶导航 ============ */
.detail-nav {
  position: sticky;
  top: 0;
  z-index: var(--z-sticky-nav);
  display: flex;
  gap: var(--space-sm);
  align-items: center;
  height: 40px;
  margin-bottom: -40px;
  padding: 0 var(--space-md);
  background: var(--color-paper);
  box-shadow: var(--shadow-card);
  opacity: 0;
  pointer-events: none;
  transition: opacity 160ms ease-out;
}

.detail-nav.is-on {
  opacity: 1;
  pointer-events: auto;
}

.detail-nav__name {
  position: absolute;
  right: 0;
  left: 0;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
  text-align: center;
  pointer-events: none;
}

.detail-nav__fav {
  flex: none;
  min-height: 30px;
  margin-left: auto;
  padding: 0 var(--space-md);
  font-family: inherit;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-inverse);
  background: var(--color-orange-deep);
  border: 0;
  border-radius: var(--radius-pill);
}

/* ============ 项目 Tab ============ */
.proj-tabs {
  display: flex;
  margin: var(--geo-tabs-gap) var(--page-gutter) 0;
}

.proj-tab {
  flex: 1;
  padding: var(--space-xs) 0;
  font-family: inherit;
  font-size: var(--text-md);
  font-weight: 500;
  color: var(--color-ink-2);
  background: transparent;
  border: 0;
}

.proj-tab.is-on {
  position: relative;
  font-weight: 800;
  color: var(--color-ink);
}

.proj-tab.is-on::after {
  content: '';
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: -1;
  height: 8px;
  background: var(--color-accent-mid);
  border-radius: var(--radius-pill);
}

/* ============ 查看全部入口 ============ */
.proj-more {
  display: flex;
  justify-content: center;
  padding: var(--space-sm) 0 0;
}

/* ============ 共享层补充（uni-app 适配） ============ */
/* .head-back--hero 已收录进全局 style/controls.scss（原型 app.css:484） */

/* .app 的 overflow:hidden 会让 .detail-nav 的 sticky 失效（粘性容器变成 .app 自身），
 * 本页封面自身已 overflow:hidden，放开 .app 裁切不影响任何视觉。 */
.app {
  overflow: visible;
}

/* 原型 .proj-row__cover img（共享层写的是 img/image，不匹配 uni-image） */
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

/* uni-app <text> 内层 <span> 会被共享层 `.proj-row__price span` 误命中（字号/内边距/左边框），
 * 页内还原为继承，保持与原型一致。 */
.proj-row__price :deep(span) {
  padding-left: 0;
  font-size: inherit;
  border-left: 0;
}
</style>
