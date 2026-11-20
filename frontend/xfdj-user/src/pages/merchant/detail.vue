<script lang="ts" setup>
/**
 * 心飞到家 · C 端商户详情
 * 1:1 复刻 docs/prototypes/c-merchant-detail.html
 * 结构：吸顶导航 → 门店封面大图 → 资料主卡（叠压）→ 资料网格 → 简介 → 服务保障
 *       → 项目 Tab → 推荐项目横卡（2 条）+ 查看全部
 * 数据：M1 先用原型示例数据（婉娜健康），后续版本接 08 接口
 */
import { onMounted, ref } from 'vue'
import { onPageScroll } from '@dcloudio/uni-app'

defineOptions({ name: 'MerchantDetail' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '商户详情',
  },
})

interface ITag { label: string }
interface IDeal {
  name: string
  tag: string
  tagline: string
  price: string
  orig: string
  durText: string
  cover: string
}
interface IFact { label: string; value: string }

const navOn = ref(false)

const stats = [
  { label: '全部', value: '153', unit: '单' },
  { label: '收藏', value: '106', unit: '' },
  { label: '直线', value: '386m', unit: '' },
]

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

const tabs: ITag[] = [
  { label: '推荐项目' },
  { label: '全部项目' },
  { label: '用户评价' },
  { label: '商户动态' },
]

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

/** 背景图滚出视口后显示吸顶导航（原型：hero 高度 − 导航高度） */
let threshold = 0
onMounted(() => {
  uni.createSelectorQuery()
    .select('.shop-cover')
    .boundingClientRect((rect) => {
      const node = Array.isArray(rect) ? rect[0] : rect
      if (node && node.height) threshold = node.height - 40
    })
    .exec()
})
onPageScroll((e) => {
  navOn.value = e.scrollTop > threshold
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">商户详情</text>

    <!-- 上滑吸顶导航（原型 .detail-nav） -->
    <view class="detail-nav" :class="{ 'is-on': navOn }">
      <view class="head-back" @tap="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <text class="detail-nav__name">婉娜</text>
      <view class="detail-nav__fav" @tap="say('收藏在后续版本接入')">收藏</view>
    </view>

    <!-- 门店封面大图 -->
    <header class="shop-cover">
      <image class="hero__img" src="/static/proto/hero/detail-hero.jpg" mode="aspectFill" />
      <view class="head-back head-back--hero" @tap="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <text class="hero__date">2026.10.01上传</text>
      <view class="hero__feed" @tap="go('/pages/merchant/feed')">商户动态 ›</view>
    </header>

    <!-- 资料主卡（向上叠压封面） -->
    <section class="profile">
      <view class="profile__head">
        <view class="profile__avatar">
          <image src="/static/proto/avatars/tech-senior.jpg" mode="aspectFill" />
        </view>
        <view class="profile__id">
          <text class="profile__name">婉娜</text>
          <text class="profile__sub">商家：<text class="b">婉娜健康</text>　地址：<text class="b">武汉市</text></text>
        </view>
        <view class="profile__fav" @tap="say('收藏在后续版本接入')">收藏</view>
      </view>
      <view class="profile__stats">
        <text>全部 <text class="b num">153</text> 单</text>
        <text>收藏 <text class="b num">106</text></text>
        <view class="spacer" />
        <text>直线 <text class="b num">386m</text></text>
      </view>
      <view class="profile__meta">
        <text class="profile__badge">优</text>
        <text class="profile__eta">最早可约今 <text class="b">14:00</text></text>
      </view>
    </section>

    <!-- 资料网格 -->
    <section class="facts" aria-label="商户资料">
      <view class="facts__grid">
        <view v-for="f in facts" :key="f.label" class="fact">{{ f.label }} <text class="b">{{ f.value }}</text></view>
      </view>
    </section>

    <!-- 简介 -->
    <text class="bio">我是高级技师从事按摩行业多年，擅长法式降压舒缓.推拿精油按摩、欢迎下单。</text>

    <!-- 服务保障条 -->
    <section class="guarantee" aria-label="服务保障">
      <text class="guarantee__title">服务保障</text>
      <view class="guarantee__items">
        <view class="guarantee__item">
          <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />爽约包退
        </view>
        <view class="guarantee__div" />
        <view class="guarantee__item">
          <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />实名认证
        </view>
        <view class="guarantee__div" />
        <view class="guarantee__item">
          <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />资质证书
        </view>
      </view>
    </section>

    <!-- 项目 Tab -->
    <nav class="proj-tabs" role="tablist" aria-label="商户内容">
      <view class="proj-tab is-on" @tap="say('当前选中：推荐项目')">推荐项目</view>
      <view class="proj-tab" @tap="go('/pages/merchant/projects')">全部项目</view>
      <view class="proj-tab" @tap="go('/pages/merchant/reviews')">用户评价</view>
      <view class="proj-tab" @tap="go('/pages/merchant/feed')">商户动态</view>
    </nav>

    <!-- 推荐项目 -->
    <section class="proj-list proj-list--tabbed" aria-label="推荐项目">
      <article v-for="d in deals" :key="d.name" class="proj-row">
        <view class="proj-row__cover">
          <image :src="d.cover" mode="aspectFill" />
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
            <view class="btn btn--primary btn--sm" @tap="go('/pages/service/detail')">去预约</view>
          </view>
        </view>
      </article>

      <nav class="proj-more" aria-label="查看更多项目">
        <view class="proj-more__link link-more" @tap="go('/pages/merchant/projects')">查看全部项目 ›</view>
      </nav>
    </section>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchant-detail.html <style>（16-78 行）逐字搬运
 * + app.css:484 `.head-back--hero`（共享层未收录，按页内私有处理）。
 * uni-app 适配：<img>→<image> 后共享层 `img/image` 选择器不匹配 uni-image，
 * 图片尺寸用 :deep(uni-image) 显式补齐；<b>→<text class="b"> 后元素选择器
 * （.profile__sub b 等）按类名补齐，值不变。 */

/* ============ 吸顶导航 ============ */
.detail-nav {
  position: sticky;
  top: 0;
  z-index: var(--z-sticky-nav);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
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
  left: 0;
  right: 0;
  text-align: center;
  pointer-events: none;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}

.detail-nav__fav {
  flex: none;
  margin-left: auto;
  min-height: 30px;
  padding: 0 var(--space-md);
  border: 0;
  border-radius: var(--radius-pill);
  background: linear-gradient(135deg, var(--color-orange-deep), var(--color-orange-dark));
  color: var(--color-ink-inverse);
  font: inherit;
  font-size: var(--text-sm);
  font-weight: 600;
}

/* ============ 门店封面 ============ */
.shop-cover {
  position: relative;
  height: var(--geo-shop-cover);
  background: var(--color-hero-bg);
  overflow: hidden;
}

.hero__img {
  position: absolute;
  right: 0;
  bottom: 0;
  display: block;
  height: 100%;
  width: auto;
  max-width: 62%;
  aspect-ratio: 768 / 960;
}

.hero__date {
  position: absolute;
  left: var(--space-md);
  bottom: var(--space-3xl);
  padding: 5px var(--space-sm);
  border-radius: var(--radius-pill);
  background: oklch(30% 0.02 60 / 0.5);
  color: var(--color-ink-inverse);
  font-size: var(--text-xs);
}

.hero__feed {
  position: absolute;
  right: var(--space-md);
  bottom: var(--space-3xl);
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  padding: 7px 14px;
  border: 0;
  border-radius: var(--radius-pill);
  background: var(--color-paper);
  color: var(--color-ink);
  font: inherit;
  font-size: var(--text-sm);
  font-weight: 600;
}

/* ============ 资料主卡 ============ */
.profile {
  position: relative;
  margin: var(--geo-profile-offset) var(--page-gutter) 0;
  padding: var(--geo-card-pad);
  background: var(--color-cat-green);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}

.profile__head {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.profile__avatar {
  flex: none;
  width: var(--geo-profile-avatar);
  height: var(--geo-profile-avatar);
  border-radius: 50%;
  overflow: hidden;
  background: var(--color-accent-mid);
  border: 3px solid var(--color-paper);
}

.profile__avatar :deep(uni-image) {
  width: 100%;
  height: 100%;
}

.profile__id {
  min-width: 0;
  flex: 1;
}

/* 原型 .profile__name 是 <div>（块级，宽度撑满 .profile__id）；vue 用 text 需补 display:block */
.profile__name {
  display: block;
  padding-right: var(--space-3xl);
  font-size: var(--text-title-xl);
  font-weight: 800;
  color: var(--color-ink);
}

.profile__sub {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

/* 原型 .profile__sub b（元素选择器），vue 用 .b 承载 */
.profile__sub .b {
  color: var(--color-ink-2);
  font-weight: 500;
}

.profile__fav {
  position: absolute;
  right: var(--space-md);
  top: var(--space-md);
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  min-height: 34px;
  padding: 0 var(--space-md);
  border: 0;
  border-radius: var(--radius-pill);
  background: linear-gradient(135deg, var(--color-orange-deep), var(--color-orange-dark));
  color: var(--color-ink-inverse);
  font: inherit;
  font-size: var(--text-sm);
  font-weight: 600;
}

.profile__stats {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  margin-top: 6px;
  font-size: var(--text-sm);
  color: var(--color-muted);
}

/* 原型 .profile__stats b */
.profile__stats .b {
  color: var(--color-ink);
  font-weight: 700;
}

.profile__stats .spacer {
  flex: 1;
}

.profile__meta {
  display: flex;
  align-items: center;
  margin-top: var(--space-2xs);
}

.profile__badge {
  flex: none;
  padding: var(--space-3xs) var(--space-2xs);
  border-radius: var(--radius-xs);
  background: var(--color-gold);
  color: var(--color-gold-ink);
  font-size: var(--text-2xs);
  font-weight: 700;
}

.profile__eta {
  margin-left: auto;
  padding: var(--space-2xs) var(--space-sm);
  border-radius: var(--radius-pill);
  background: var(--color-accent-soft-2);
  font-size: var(--text-sm);
  color: var(--color-accent-deep);
  font-weight: 500;
}

/* 原型 .profile__eta b */
.profile__eta .b {
  color: var(--color-accent-ink);
  font-weight: 700;
}

/* ============ 资料网格 ============ */
.facts {
  margin: var(--geo-facts-gap) var(--page-gutter) 0;
  padding: var(--geo-card-pad);
  background: var(--color-card-green);
  border-radius: var(--radius-card);
}

.facts__grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  row-gap: var(--geo-facts-row-gap);
}

.fact {
  font-size: var(--text-sm);
  color: var(--color-muted);
}

/* 原型 .fact b */
.fact .b {
  color: var(--color-ink);
  font-weight: 700;
}

/* ============ 简介 ============ */
.bio {
  display: block;
  margin: var(--space-md) var(--page-gutter) 0;
  font-size: var(--text-md);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

/* ============ 服务保障 ============ */
.guarantee {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin: var(--geo-guarantee-gap) var(--page-gutter) 0;
  padding: var(--space-sm) var(--geo-card-pad);
  border-radius: var(--radius-card);
  background: var(--color-accent-soft-2);
}

.guarantee__title {
  flex: none;
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-md);
  font-weight: 800;
  color: var(--color-ink);
}

.guarantee__items {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: var(--space-sm);
}

.guarantee__item {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-2);
  white-space: nowrap;
}

/* 原型 .guarantee__item svg（18×18）；<i-43> 无对应素材，取语义最近的 i-48（对勾） */
.guarantee__item :deep(uni-image) {
  width: 18px;
  height: 18px;
  color: var(--color-kk-top);
}

.guarantee__div {
  width: 1px;
  height: 16px;
  background: var(--color-rule-strong);
}

/* ============ 项目 Tab ============ */
.proj-tabs {
  display: flex;
  margin: var(--geo-tabs-gap) var(--page-gutter) 0;
}

.proj-tab {
  flex: 1;
  border: 0;
  background: transparent;
  color: var(--color-ink-2);
  font: inherit;
  font-size: var(--text-md);
  font-weight: 500;
  padding: var(--space-xs) 0;
}

.proj-tab.is-on {
  position: relative;
  color: var(--color-ink);
  font-weight: 800;
}

.proj-tab.is-on::after {
  content: "";
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 8px;
  border-radius: var(--radius-pill);
  background: var(--color-accent-mid);
  z-index: -1;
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
  font-size: inherit;
  padding-left: 0;
  border-left: 0;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：商户详情各区块加载即错峰轻升（仅一次）。
 * 点按反馈：项目 Tab、去预约、查看更多按下微缩，过渡走令牌。 */
@keyframes md-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > section,
.app > nav.proj-tabs {
  animation: md-rise var(--dur-long) var(--ease-out) both;
}

.app > section:nth-of-type(1) { animation-delay: 0ms; }
.app > section:nth-of-type(2) { animation-delay: 60ms; }
.app > section:nth-of-type(3) { animation-delay: 120ms; }
.app > nav.proj-tabs { animation-delay: 180ms; }

.proj-tab,
.link-more,
.btn {
  transition: transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
  }
}

.btn--primary:active {
  box-shadow: 0 2px 6px -2px oklch(55% 0.16 155 / 0.5);
}
</style>
