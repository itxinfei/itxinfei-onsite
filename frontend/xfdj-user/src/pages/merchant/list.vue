<script lang="ts" setup>
/**
 * 心飞到家 · C 端商户列表
 * 1:1 复刻 docs/prototypes/c-merchants.html
 * 结构：搜索条（城市 + 输入 + 搜索）→ 筛选 chip 条 → 商户卡列表（5 条）
 * 数据：M1 先用原型示例数据（5 家商户），后续版本接 08 接口
 */
import { ref } from 'vue'
import DemoBadge from '@/components/demo-badge.vue'
import MerchantCard from './_components/merchant-card.vue'
import type { IMerchant } from './_components/merchant-types'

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
    <section class="stack rise" aria-label="商户列表">
      <MerchantCard
        v-for="item in list"
        :key="item.id"
        :item="item"
        @open="say('商户详情在后续版本开放')"
        @order="say('该城市暂未开通服务')"
      />
    </section>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchants.html <style>（商户卡私有组件）+ app.css 共享层 */
/* 商户卡样式已随 MerchantCard 组件搬走，本页只留搜索条的 uni-app 适配：
 * 卡片内部（头像 64 / 优标 20 / 标签 / 服务胶囊 / 收藏消息数）见组件私有样式。
 * 原页内 `.stack` 的 ml-rise 入场与 `.merchant/.merchant__action:active` 已删：
 * uni-app 的 view 不支持 `:active`，按压一律走 `hover-class="press-hover"`；
 * 入场动画改共享 `.rise`（本地 keyframes 会被 scoped 哈希，兄弟组件取不到）。 */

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
</style>
