<script lang="ts" setup>
/**
 * 心飞到家 · C 端商户列表
 * 1:1 复刻 docs/prototypes/c-merchants.html
 * 结构：搜索条（城市 + 输入 + 搜索）→ 筛选 chip 条 → 商户卡列表（5 条）
 * 数据：M1 先用原型示例数据（5 家商户），后续版本接 08 接口
 */
import { ref } from 'vue'
import DemoBadge from '@/components/demo-badge.vue'

defineOptions({ name: 'MerchantList' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '商户列表',
  },
})

interface IChip {
  label: string
  tip: string
  on: boolean
}

interface ITag {
  label: string
  cls: string
}

interface IMerchant {
  id: string
  name: string
  avatar: string
  badge: string
  tags: ITag[]
  eta: string
  score?: string
  shop: string
  orders: string
  serve: string
  fee: string
  fav: string
  msg: string
}

/** 筛选 chip 条（原型 6 项；均只出轻提示，无筛选行为） */
const CHIPS = ref<IChip[]>([
  { label: '热门推荐', tip: '当前选中：热门推荐', on: true },
  { label: '调理', tip: '调理筛选在后续版本开放', on: false },
  { label: '保健', tip: '保健筛选在后续版本开放', on: false },
  { label: '免出行费', tip: '免出行费筛选在后续版本开放', on: false },
  { label: '极速', tip: '极速筛选在后续版本开放', on: false },
])

const list = ref<IMerchant[]>([
  {
    id: '1',
    name: '婉娜',
    avatar: '/static/proto/avatars/avatar-w1.jpg',
    badge: '优',
    tags: [],
    eta: '最早可约今 14:00',
    score: '5.0分',
    shop: '婉娜健康',
    orders: '全部 153 单',
    serve: '可服务',
    fee: '免出行费',
    fav: '106',
    msg: '143',
  },
  {
    id: '2',
    name: '金婉',
    avatar: '/static/proto/avatars/tech-expert.jpg',
    badge: '优',
    tags: [{ label: '极速达', cls: 'mtag--fast' }],
    eta: '最早可约今 14:00',
    score: '5.0分',
    shop: '金婉健康',
    orders: '半年 125 单',
    serve: '可服务',
    fee: '免出行费',
    fav: '115',
    msg: '117',
  },
  {
    id: '3',
    name: '刘诗佳',
    avatar: '/static/proto/avatars/tech-care.jpg',
    badge: '优',
    tags: [{ label: '初见', cls: 'mtag--new' }],
    eta: '最早可约今 14:00',
    score: '5.0分',
    shop: '诗佳个体',
    orders: '一年 444 单',
    serve: '可服务',
    fee: '免出行费',
    fav: '8048',
    msg: '432',
  },
  {
    id: '4',
    name: '张艺希',
    avatar: '/static/proto/avatars/avatar-w2.jpg',
    badge: '优',
    tags: [
      { label: '新人', cls: 'mtag--new' },
      { label: '极速达', cls: 'mtag--fast' },
    ],
    eta: '最早可约今 14:00',
    shop: '艺希健康',
    orders: '30日 20 单',
    serve: '可服务',
    fee: '免出行费',
    fav: '14',
    msg: '0',
  },
  {
    id: '5',
    name: '卿秀秀',
    avatar: '/static/proto/avatars/tech-senior.jpg',
    badge: '优',
    tags: [{ label: '极速达', cls: 'mtag--fast' }],
    eta: '最早可约今 14:00',
    score: '5.0分',
    shop: '秀秀健康',
    orders: '30日 19 单',
    serve: '可服务',
    fee: '免出行费',
    fav: '10',
    msg: '13',
  },
])

/* ============ 交互 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">商户列表</text>

    <!-- A 顶区：搜索条 -->
    <header class="page-head page-head--soft">
      <view class="search-bar">
        <view class="search-bar__city" @tap="say('城市选择在后续版本开放')" hover-class="press-hover" :hover-stay-time="80">
          未知城市
          <image class="icon" src="/static/proto/icons/i-06.svg" mode="aspectFit" />
        </view>
        <view class="search-bar__divider" />
        <image class="search-bar__icon" src="/static/proto/icons/i-search-muted.svg" mode="aspectFit" />
        <input class="search-bar__input" type="search" placeholder="请搜索商户姓名">
        <view class="search-bar__btn" @tap="say('商户搜索在后续版本开放')" hover-class="press-hover" :hover-stay-time="80">
          搜索
        </view>
      </view>
    </header>

    <!-- 演示数据角标（56 计划 §5-Q3 甲：M1 无接口，展示原型示例数据） -->
    <view class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">当前展示原型示例数据，后续版本接入真实接口</text>
    </view>

    <!-- B 筛选 chip 条 -->
    <view class="chips chips--scroll" role="tablist" aria-label="商户筛选">
      <view
        v-for="c in CHIPS"
        :key="c.label"
        class="chip chip--lg"
        :class="{ 'is-on': c.on }"
        @tap="say(c.tip)"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        {{ c.label }}
      </view>
      <view class="chip chip--lg chip--more" aria-label="更多筛选" @tap="say('更多筛选在后续版本开放')" hover-class="press-hover" :hover-stay-time="80">
        <image class="icon" src="/static/proto/icons/i-06.svg" mode="aspectFit" />
      </view>
    </view>

    <!-- C 商户卡列表 -->
    <section class="stack" aria-label="商户列表">
      <article
        v-for="item in list"
        :key="item.id"
        class="merchant"
        @tap="say('商户详情在后续版本开放')"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        <view class="merchant__avatar">
          <text class="merchant__badge">{{ item.badge }}</text>
          <image :src="item.avatar" lazy-load mode="aspectFill" />
        </view>

        <view class="merchant__body">
          <view class="merchant__row1">
            <text class="merchant__name">{{ item.name }}</text>
            <text
              v-for="t in item.tags"
              :key="t.label"
              class="mtag"
              :class="t.cls"
            >
              {{ t.label }}
            </text>
            <text class="merchant__eta">{{ item.eta }}</text>
          </view>

          <view class="merchant__row2">
            <text v-if="item.score" class="merchant__score num">{{ item.score }}</text>
            <text v-if="item.score" class="merchant__sep" />
            <text class="merchant__shop">{{ item.shop }}</text>
            <text class="merchant__orders">{{ item.orders }}</text>
          </view>

          <view class="merchant__row3">
            <view class="merchant__tags">
              <text class="merchant__serve">{{ item.serve }}</text>
              <text class="merchant__fee">{{ item.fee }}</text>
            </view>
            <view class="merchant__social">
              <view class="merchant__meta">
                <image class="icon" src="/static/proto/icons/i-heart-muted.svg" mode="aspectFit" />{{ item.fav }}
              </view>
              <view class="merchant__meta">
                <image class="icon" src="/static/proto/icons/i-im.svg" mode="aspectFit" />{{ item.msg }}
              </view>
            </view>
          </view>
        </view>

        <view class="merchant__action card-cta" @tap.stop="say('该城市暂未开通服务')">
          去下单
        </view>
      </article>
    </section>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchants.html <style>（商户卡私有组件）+ app.css 共享层 */

/* ============ 商户卡 ============ */
.merchant {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--geo-merchant-card-pad);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.merchant__avatar {
  position: relative;
  flex: none;
  width: 64px;
  height: 64px;
}

/* 原型 .merchant__avatar img；uni-app H5 下 <image> 渲染为 uni-image */
.merchant__avatar :deep(uni-image) {
  width: 64px;
  height: 64px;
  border-radius: 50%;
}

.merchant__badge {
  position: absolute;
  left: -4px;
  top: -4px;
  display: grid;
  place-items: center;
  width: 20px;
  height: 20px;
  border-radius: var(--radius-2xs);
  background: var(--color-gold);
  color: var(--color-gold-ink);
  font-size: var(--text-2xs);
  font-weight: 700;
}

.merchant__body {
  min-width: 0;
  flex: 1;
}

.merchant__row1 {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
}

.merchant__name {
  flex: none;
  white-space: nowrap;
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--color-ink);
}

.mtag {
  flex: none;
  display: inline-flex;
  align-items: center;
  gap: var(--space-3xs);
  padding: 1px var(--space-2xs);
  border-radius: var(--radius-xs);
  font-size: var(--text-2xs);
  font-weight: 600;
  line-height: 1.5;
  white-space: nowrap;
}

.mtag--fast {
  background: var(--color-soft-pink);
  color: var(--color-alert-strong);
}

.mtag--new {
  background: var(--color-accent-soft-2);
  color: var(--color-accent-ink);
}

.merchant__eta {
  margin-left: auto;
  flex: none;
  white-space: nowrap;
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-accent-deep);
}

.merchant__row2 {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-2xs);
  font-size: var(--text-sm);
  white-space: nowrap;
}

.merchant__score {
  color: var(--color-alert-strong);
  font-weight: 700;
}

.merchant__sep {
  width: 1px;
  height: 12px;
  background: var(--color-rule-strong);
}

.merchant__shop {
  color: var(--color-muted);
}

.merchant__orders {
  color: var(--color-muted);
}

.merchant__row3 {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.merchant__tags {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
}

.merchant__social {
  margin-left: auto;
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
}

.merchant__serve {
  flex: none;
  display: inline-flex;
  align-items: center;
  padding: 3px var(--space-sm);
  border-radius: var(--radius-pill);
  background: var(--color-kk-top);
  color: var(--color-on-accent);
  font-size: var(--text-xs);
  font-weight: 600;
}

.merchant__meta {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  color: var(--color-muted);
  font-size: var(--text-xs);
}

.merchant__meta :deep(uni-image) {
  width: 15px;
  height: 15px;
}

.merchant__fee {
  display: inline-flex;
  align-items: center;
  padding: 3px var(--space-sm);
  border-radius: var(--radius-pill);
  background: var(--color-accent-soft-2);
  color: var(--color-accent-ink);
  font-size: var(--text-xs);
  font-weight: 600;
}

/* 原型 .search-bar__input::placeholder；uni-input 的占位节点是内部 .uni-input-placeholder */
.search-bar__input :deep(.uni-input-placeholder) {
  color: var(--color-muted);
}

/* 原型 .search-bar__city / .search-bar__btn 是 <button>，浏览器默认 padding 1px 6px
 * 参与宽度与高度构成；vue 用 view 无默认 padding，显式补齐保持 1:1。 */
.search-bar__city,
.search-bar__btn {
  padding: 1px 6px;
}

/* 原型 .search-bar__input 是原生 <input>，UA 默认 padding 1px 2px，
 * 高度 = line-height 22.4 + 2 = 24.4；uni-input 固定 height/min-height 1.4em(19.6)，
 * 需显式覆盖为「行高 + 上下 padding」同值（--text-md*--leading-body = 22.4）。 */
.search-bar__input {
  height: calc(var(--text-md) * var(--leading-body) + var(--space-3xs));
  padding: 0 var(--space-3xs);
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：商户列表加载即一次轻升（仅一次）。
 * 点按反馈：筛选 chip、商户卡、去下单 CTA 按下微缩，过渡走令牌。 */
@keyframes ml-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.stack {
  animation: ml-rise var(--dur-long) var(--ease-out) both;
}

.chip {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    border-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}

.merchant {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.985);
    box-shadow: var(--shadow-lift);
  }
}

.merchant__action {
  transition: transform var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}
</style>
