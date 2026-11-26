<script lang="ts" setup>
import DealCard from '@/components/deal-card.vue'
import HomeHero from './_components/home-hero.vue'
import IndexCatSplit from './_components/cat-split.vue'
import { computed, ref } from 'vue'
import { onLoad, onPullDownRefresh } from '@dcloudio/uni-app'
import { getBanners, getCategories, getCities, getRecommend, getReviewFeed } from '@/api/home'
import type { IBanner, ICategoryNode, ICity, IRecommendTherapist, IReviewFeedItem } from '@/api/types/home'

defineOptions({ name: 'Home' })

definePage({
  type: 'home',
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '首页',
    enablePullDownRefresh: true,
  },
})

/* ============================================================
 * 心飞到家 · C 端首页
 * 1:1 复刻 docs/prototypes/c-home.html（结构 / 文案 / 样式 / 素材）
 * 单位保持原型 px（H5 端 1:1）；静态值为降级兜底，优先由 08 接口承载
 * ============================================================ */

/* ============ API 数据层（08 §2.2，降级：后端不可用时保持原型静态值） ============ */
const banners = ref<IBanner[]>([])
const categories = ref<ICategoryNode[]>([])
const cities = ref<ICity[]>([])
const recommendTherapists = ref<IRecommendTherapist[]>([])
const reviewList = ref<IReviewFeedItem[]>([])

const cityName = computed(() => cities.value[0]?.cityName || '武汉')

async function loadHomeData() {
  const tasks: Promise<unknown>[] = [
    getBanners().then((res) => { banners.value = res }).catch(() => {}),
    getCategories().then((res) => { categories.value = res }).catch(() => {}),
    getCities().then((res) => { cities.value = res }).catch(() => {}),
    getRecommend().then((res) => { recommendTherapists.value = res.therapists }).catch(() => {}),
  ]
  await Promise.allSettled(tasks)
  // 评价流依赖城市 ID（08 §2.2 review-feed?cityId=）
  const cityId = cities.value[0]?.cityId
  if (cityId) {
    getReviewFeed(cityId)
      .then((res) => {
        reviewList.value = res.list
      })
      .catch(() => {})
  }
}

interface IDeal {
  name: string
  tag: string
  count: string
  tagline: string
  price: string
  orig: string
  dur: number
  durText: string
  cover: string
  avatar: string
}

const coupons = ['40', '30', '20', '10']

const deals = ref<IDeal[]>([
  { name: '法式SPA', tag: '保健', count: '超341w人选择', tagline: '释放压力 舒缓疲劳', price: '498', orig: '598', dur: 120, durText: '120分钟', cover: '/static/proto/deals/deal-shoulder.jpg', avatar: '/static/proto/avatars/tech-senior.jpg' },
  { name: '泰式SPA', tag: '保健', count: '超172w人选择', tagline: '缺乏运动 腰腿酸软', price: '398', orig: '498', dur: 120, durText: '120分钟', cover: '/static/proto/deals/deal-thai.jpg', avatar: '/static/proto/avatars/tech-senior.jpg' },
  { name: '中式推拿', tag: '保健', count: '超390w人选择', tagline: '放松身心 缓解疲劳', price: '218', orig: '318', dur: 60, durText: '60分钟', cover: '/static/proto/deals/deal-tuina.jpg', avatar: '/static/proto/avatars/tech-senior.jpg' },
  { name: '沉浸式头部减压', tag: '调理', count: '已售41w+单', tagline: '头疗 面部护理', price: '298', orig: '398', dur: 80, durText: '80分钟', cover: '/static/proto/deals/deal-head.jpg', avatar: '/static/proto/avatars/tech-senior.jpg' },
  { name: '脊柱舒压', tag: '调理', count: '已售177w+单', tagline: '减轻脊椎压力', price: '218', orig: '318', dur: 60, durText: '60分钟', cover: '/static/proto/deals/deal-spine.jpg', avatar: '/static/proto/avatars/tech-senior.jpg' },
])

/* ============ 交互（M1 占位） ============ */
function handleSearch() {
  uni.navigateTo({ url: '/pages/search/index' })
}
function handleCity() {
  uni.showToast({ title: '武汉单城运营中', icon: 'none' })
}
function handleNotify() {
  uni.switchTab({ url: '/pages/message/list' })
}
function handleOrder() {
  uni.switchTab({ url: '/pages/order/list' })
}
function handleKk() {
  uni.showToast({ title: '功能即将上线', icon: 'none' })
}
function handleCatMore() {
  uni.navigateTo({ url: '/pages/therapist/list' })
}
function handlePublic() {
  uni.showToast({ title: '心飞公益即将上线', icon: 'none' })
}
function handleCoupon() {
  uni.showToast({ title: '优惠券在后续版本开放，一期先看首页', icon: 'none' })
}

/* ============ 预约弹层（复刻原型 sheet） ============ */
const sheetOpen = ref(false)
const sheetDone = ref(false)
const durOptions = [60, 90, 120]
const timeSlots = ['19:40', '20:10', '21:30', '22:00', '22:40', '明天 09:00']
const disabledSlots = new Set(['22:40'])
const address = '家里 · 黄冈 西湖桥路 12 号'

const current = ref<IDeal>(deals.value[0])
const selectedDur = ref(60)
const selectedTime = ref('19:40')

function openSheet(deal: IDeal) {
  current.value = deal
  selectedDur.value = deal.dur
  selectedTime.value = '19:40'
  sheetDone.value = false
  sheetOpen.value = true
}
function closeSheet() {
  sheetOpen.value = false
  sheetDone.value = false
}
function sum() {
  const base = Number(current.value.price)
  const extra = selectedDur.value === 60 ? 0 : (selectedDur.value === 90 ? 60 : 118)
  return Math.round(base + extra)
}
function confirmBook() {
  sheetDone.value = true
}
function pickTime(t: string) {
  if (disabledSlots.has(t))
    return
  selectedTime.value = t
}

onLoad(() => {
  loadHomeData()
})

// 下拉刷新：重新拉取首页数据（54 报告 U-P1-5）
onPullDownRefresh(async () => {
  await loadHomeData()
  uni.stopPullDownRefresh()
})
</script>

<template>
  <view class="app">
    <!-- 通栏绿头：品牌 + 背书 + 剪影 + 功能金刚（子组件 home-hero） -->
    <HomeHero
      :city-name="cityName"
      @city="handleCity"
      @notify="handleNotify"
      @order="handleOrder"
      @search="handleSearch"
      @kk="handleKk"
    />

    <!-- 分类双栏：保健调理入口 + 心飞公益（子组件 cat-split） -->
    <IndexCatSplit @more="handleCatMore" @public="handlePublic" />

    <!-- 新人专享大礼包 -->
    <view class="gift">
      <view class="gift__head">
        <image class="gift__icon" src="/static/proto/icons/gift-icon.svg" mode="aspectFit" />
        <view class="gift__title">
          <text>新人专享 </text>
          <text class="b">· 大礼包</text>
        </view>
        <text class="gift__more link-more link-more--warm" hover-class="press-hover" hover-stay-time="80" @tap="handleCoupon">更多优惠券 ›</text>
      </view>
      <view class="gift__coupons">
        <view v-for="amount in coupons" :key="amount" class="coupon">
          <view class="coupon__amount">
            <text class="small">¥</text>
            <text>{{ amount }}</text>
          </view>
          <text class="coupon__name">现金券</text>
          <view class="coupon__use" hover-class="press-hover" hover-stay-time="80" @tap="handleCoupon">
            去使用
          </view>
        </view>
      </view>
    </view>

    <!-- 推荐项目：全宽横卡列表 -->
    <view class="section deal-section">
      <view class="sec-head">
        <text class="h2">推荐项目</text>
      </view>
      <view class="proj-list proj-list--bleed proj-list--flush">
        <DealCard
          v-for="d in deals"
          :key="d.name"
          :deal="d"
          hover-class="press-hover"
          hover-stay-time="80"
          @tap="openSheet(d)"
        />
      </view>
    </view>

    <!-- 预约弹层（复刻原型 sheet） -->
    <view v-if="sheetOpen" class="sheet-scrim" @tap="closeSheet" />
    <view v-if="sheetOpen" class="sheet" :class="{ 'is-done': sheetDone }">
      <view class="sheet__grab" />
      <view class="sheet__head">
        <view class="avatar">
          <image :src="current.avatar" mode="aspectFill" />
        </view>
        <view class="sheet__who">
          <text class="p">张小芳 · {{ current.name }}</text>
          <text class="span">4.9 分 · 8 年经验 · 800 m · 可上门</text>
        </view>
        <view class="sheet__close" aria-label="关闭" hover-class="press-hover" hover-stay-time="80" @tap="closeSheet">
          <image src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" />
        </view>
      </view>
      <view class="sheet__body">
        <view class="sheet__field">
          <view class="sheet__label">
            <text>服务时长</text>
          </view>
          <view class="sheet__opts">
            <view
              v-for="d in durOptions"
              :key="d"
              class="sheet__opt"
              :class="{ 'is-on': selectedDur === d }"
              hover-class="press-hover"
              hover-stay-time="80"
              @tap="selectedDur = d"
            >
              <text>{{ d }} 分钟</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <view class="sheet__label">
            <text>上门时间 </text>
            <text class="span">今天 11 月 14 日</text>
          </view>
          <view class="sheet__grid">
            <view
              v-for="t in timeSlots"
              :key="t"
              class="sheet__slot"
              :class="{ 'is-on': selectedTime === t, 'is-disabled': disabledSlots.has(t) }"
              hover-class="press-hover"
              hover-stay-time="80"
              @tap="pickTime(t)"
            >
              <text>{{ t }}</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <view class="sheet__label">
            <text>服务地址 </text>
            <text class="span">下单后可修改</text>
          </view>
          <view class="sheet__opts">
            <view class="sheet__opt is-on">
              <text>{{ address }}</text>
            </view>
          </view>
        </view>
      </view>
      <view class="sheet__foot">
        <view class="sheet__sum">
          <text class="span">合计</text>
          <text class="b">¥{{ sum() }}</text>
        </view>
        <view class="btn btn--primary" hover-class="press-hover" hover-stay-time="80" @tap="confirmBook">
          确认预约
        </view>
      </view>
      <view class="sheet__done">
        <view class="sheet__tick">
          <image src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" class="tick-icon" />
        </view>
        <text class="h3">预约已提交</text>
        <view class="p">
          <text>技师 </text>
          <text class="b">张小芳</text>
          <text> 已接单，{{ selectedTime }} 上门提供 </text>
          <text class="b">{{ current.name }} {{ selectedDur }} 分钟</text>
          <text> 合计 ¥{{ sum() }}，下单预付</text>
        </view>
        <view class="btn btn--primary" hover-class="press-hover" hover-stay-time="80" @tap="closeSheet">
          完成
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* ============================================================
 * 1:1 复刻 docs/prototypes/c-home.html <style> + app.css 共享原语
 * 单位保持原型 px（H5 端 1:1 渲染，与原型逐像素一致）
 * ============================================================ */

/* ── 移动壳 .app 已收敛到全局 style/app-shell.scss ── */

/* 绿头（.hero 段）已拆到 _components/home-hero.vue，
 * 分类双栏（.cat-grid / .cat-card 段）已拆到 _components/cat-split.vue，
 * 页面不再重复定义这两块的类。 */

/* ============ 新人专享大礼包券条 ============ */
.gift {
  position: relative;
  height: var(--geo-gift-h);
  padding: 7px 10px;
  margin: var(--geo-section-gap) var(--page-gutter) 0;
  overflow: hidden;
  background: var(--color-coupon-bg);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.gift__head {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-bottom: var(--space-tight);
}

.gift__icon {
  width: var(--icon-md);
  height: var(--icon-md);
}

.gift__title {
  font-family: var(--font-display);
  font-size: var(--text-base);
  font-weight: 800;
  color: var(--color-ink);

  .b {
    font-weight: 800;
    color: var(--color-alert-strong);
  }
}

/* .gift__more 无独立规则：原型也没有 margin-left:auto，紧跟标题（x=193.3）右侧留空 */

.gift__coupons {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-xs);
}

.coupon {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  justify-self: start;
  width: 70px;
  padding: var(--space-2xs);
  background: var(--color-coupon-inner);
  border-radius: var(--radius-xs);
  /* 券内白描边：与票面底色一致，走令牌不写裸 #fff */
  box-shadow: 0 0 0 1px var(--color-paper);

  &::before,
  &::after {
    content: '';
    position: absolute;
    top: 50%;
    width: var(--space-snug);
    height: var(--space-snug);
    background: var(--color-coupon-bg);
    border-radius: 50%;
    transform: translateY(-50%);
  }

  &::before {
    left: -5px;
  }

  &::after {
    right: -5px;
  }
}

.coupon__amount {
  display: flex;
  align-items: baseline;
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 800;
  line-height: 1;
  color: var(--color-alert-cta);

  .small {
    margin-right: 1px;
    font-size: var(--text-xs);
    font-weight: 700;
  }
}

.coupon__name {
  font-size: var(--text-xs);
  color: var(--color-coupon-name);
}

.coupon__use {
  align-self: flex-start;
  width: 65px;
  height: 21px;
  margin: 3px 0 0;
  font-size: var(--text-xs);
  font-weight: 700;
  line-height: 21px;
  color: var(--color-paper);
  text-align: center;
  background: var(--color-coupon-cta);
  border-radius: var(--radius-xs);
}

/* ============ 推荐项目（共享 .proj-list / .proj-row） ============ */
/* 原型 .section { margin-top; padding-inline: var(--page-gutter) }：
 * 少了 padding-inline 会让 .sec-head 从 x=12 挪到 0（标题左移 12） */
.section {
  margin-top: var(--geo-section-gap);
  padding: 0 var(--page-gutter);
}

.sec-head {
  display: flex;
  align-items: baseline;
  gap: var(--space-xs);
  padding-left: 9px;
  margin-bottom: var(--space-sm);

  .h2 {
    font-family: var(--font-display);
    font-size: var(--text-lg);
    /* 行高走全局 .h2（--leading-tight），原型 18×1.18=21.2 */
    font-weight: 800;
    letter-spacing: -0.01em;
    color: var(--color-ink-deep);
  }
}

/* 原型共享 .proj-list { padding: --space-md --page-gutter 0 }；
 * --bleed 左右归 0（由外层 .section 承担 12），--flush 顶部归 0 */
.proj-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: var(--space-md) var(--page-gutter) 0;

  &--bleed {
    padding-left: 0;
    padding-right: 0;
  }

  &--flush {
    padding-top: 0;
  }
}

.proj-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  height: var(--geo-deal-row-h);
  padding: var(--geo-deal-pad);
  overflow: hidden;
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.proj-row__cover {
  position: relative;
  flex: none;
  width: var(--geo-deal-cover);
  height: var(--geo-deal-cover);
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-xs);

  image {
    width: 100%;
    height: 100%;
  }
}

.proj-row__body {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.proj-row__top {
  display: flex;
  align-items: center;
  gap: var(--space-tight);
}

.proj-row__name {
  display: block;
  max-width: 100%;
  overflow: hidden;
  font-size: var(--text-md);
  font-weight: 800;
  color: var(--color-ink-deep);
  white-space: nowrap;
  text-overflow: ellipsis;
}

.proj-row__count {
  margin-left: auto;
  font-size: var(--text-2xs);
  color: var(--color-muted);
  white-space: nowrap;
}

.proj-row__tagline {
  display: block;
  align-self: flex-start;
  margin-top: 5px;
  overflow: hidden;
  font-size: var(--text-xs);
  color: var(--color-ink-2);
  white-space: nowrap;
  text-overflow: ellipsis;
}

.proj-row__foot {
  display: flex;
  align-items: center;
  margin-top: var(--space-xs);
}

.proj-row__price {
  display: flex;
  align-items: baseline;
  gap: var(--space-tight);

  .b {
    font-family: var(--font-num);
    font-size: var(--text-xl);
    font-weight: 800;
    color: var(--color-alert-cta);
  }

  .s {
    font-size: var(--text-sm);
    color: var(--color-muted);
  }

  .dur {
    padding-left: var(--space-xs);
    font-size: var(--text-sm);
    color: var(--color-muted);
    border-left: 1px solid var(--color-rule);
  }
}

/* 共享按钮 / 标签 / 轻链接（.btn / .btn--primary / .btn--sm / .proj-row__foot .btn /
   .tag / .tag--brand / .link-more）已由 controls.scss 与 app-shell.scss 承载，
   页面不再复制一份。原页面版 .btn--primary 用的 --shadow-btn 已回填到 controls.scss。 */

/* .tag / .tag--brand / .link-more / .link-more--warm 同样由全局承载，页面不再覆盖。 */

/* ============ 预约弹层（复刻原型 sheet） ============ */
.sheet-scrim {
  position: fixed;
  inset: 0;
  z-index: var(--z-modal);
  background: color-mix(in oklab, var(--color-ink) 42%, transparent);
}

.sheet {
  position: fixed;
  bottom: 0;
  left: 50%;
  z-index: calc(var(--z-modal) + 1);
  display: flex;
  flex-direction: column;
  width: 100%;
  max-height: 86vh;
  background: var(--color-paper);
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
  box-shadow: 0 -12px 40px -18px color-mix(in oklab, var(--color-ink) 50%, transparent);
  transform: translateX(-50%);
}

.sheet__grab {
  flex: none;
  width: 36px;
  height: var(--space-2xs);
  margin: var(--space-xs) auto 0;
  background: var(--color-rule-strong);
  border-radius: var(--radius-pill);
}

.sheet__head {
  flex: none;
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  padding: var(--space-sm) var(--page-gutter) var(--space-snug);
}

.sheet__head .avatar {
  flex: none;
  width: 44px;
  height: 44px;
  overflow: hidden;
  border-radius: 50%;

  image {
    width: 100%;
    height: 100%;
  }
}

.sheet__who {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: var(--space-3xs);
  min-width: 0;
}

.sheet__who .p {
  font-size: var(--text-base);
  font-weight: 800;
  line-height: 1.2;
}

.sheet__who .span {
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.sheet__close {
  position: relative;
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  margin-left: auto;
  background: var(--color-paper-3);
  border-radius: 50%;

  image {
    width: 14px;
    height: 14px;
  }

  /* 热区：32×32 → 44×44（09 §1.4.18 透明 ::after 外扩，视觉零变化） */
  &::after {
    content: '';
    position: absolute;
    inset: -6px;
    border-radius: inherit;
  }
}

.sheet__body {
  flex: 1;
  padding: 0 var(--page-gutter) var(--space-xs);
  overflow-y: auto;
}

.sheet__field {
  margin-top: 14px;
}

.sheet__label {
  display: flex;
  align-items: baseline;
  gap: var(--space-tight);
  margin-bottom: var(--space-xs);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink);

  .span {
    font-size: var(--text-xs);
    font-weight: 500;
    color: var(--color-muted);
  }
}

.sheet__opts {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-xs);
}

.sheet__opt {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  height: var(--control-h-sm);
  padding: 0 14px;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-pill);

  &.is-on {
    font-weight: 700;
    color: var(--color-accent-ink);
    background: var(--color-accent-soft);
    border-color: var(--color-accent);
  }
}

.sheet__grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: var(--space-xs);
}

.sheet__slot {
  display: grid;
  place-items: center;
  height: var(--control-h);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-xs);

  &.is-on {
    color: var(--color-accent-ink);
    background: var(--color-accent-soft);
    border-color: var(--color-accent);
  }

  &.is-disabled {
    color: var(--color-muted);
    background: var(--color-paper-2);
    text-decoration: line-through;
  }
}

.sheet__foot {
  flex: none;
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  padding: var(--space-sm) var(--page-gutter) calc(var(--space-sm) + env(safe-area-inset-bottom));
  border-top: 1px solid var(--color-rule);
}

.sheet__sum {
  display: flex;
  flex-direction: column;
  gap: 1px;

  .span {
    font-size: var(--text-xs);
    color: var(--color-muted);
  }

  .b {
    font-family: var(--font-num);
    font-size: var(--text-xl);
    line-height: 1;
    color: var(--color-alert);
  }
}

.sheet__foot .btn {
  min-height: 42px;
  padding: 0 var(--space-lg);
  margin-left: auto;
  font-size: var(--text-control);
  font-weight: 700;
}

.sheet__done {
  display: none;
  flex-direction: column;
  align-items: center;
  gap: var(--space-snug);
  padding: 18px var(--space-lg) 26px;
  text-align: center;
}

.sheet.is-done .sheet__body,
.sheet.is-done .sheet__foot {
  display: none;
}

.sheet.is-done .sheet__done {
  display: flex;
}

.sheet__tick {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: 50%;

  .tick-icon {
    width: 26px;
    height: 26px;
  }
}

.sheet__done .h3 {
  font-family: var(--font-display);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink);
}

.sheet__done .p {
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

.sheet__done .btn {
  min-height: 42px;
  padding: 0 28px;
  margin-top: 6px;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：首页各区块加载即错峰轻升（仅一次），keyframes 见全局 app-shell.scss。
 * 点按反馈：金刚区、搜索入口、分类卡、按钮按下微缩，过渡走令牌。 */
/* 首屏两块（hero 0ms / cat-grid 50ms）已在各自子组件内按同一 keyframes 入场，
 * 这里只管下方两块：100ms / 150ms 错峰。keyframes idx-rise 定义在全局 app-shell.scss。 */
.gift,
.deal-section {
  animation: idx-rise var(--dur-long) var(--ease-out) both;
}

.gift {
  animation-delay: 100ms;
}

.deal-section {
  animation-delay: 150ms;
}

/* 金刚区 / 搜索入口 / 轻链接 / 按钮的 hover·active·focus 已上收
   src/style/controls.scss「交互反馈统一口径」，页面不再重定义共享组件。 */

/* 分类卡（首页私有组件）：悬停抬升只在有指针悬停能力的设备，触摸端不做，
   否则 tap 完会留在浮起态。 */
.cat-card {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  @media (hover: hover) {
    &:hover {
      transform: translateY(-2px);
      box-shadow: var(--shadow-lift);
    }
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.98);
    box-shadow: var(--shadow-lift);
  }
}

@media (prefers-reduced-motion: reduce) {
  /* 入场动效一律取消（系统开了「减弱动态效果」不该有位移） */
  .gift,
  .deal-section {
    animation: none;
  }
}

/* .btn 的 hover / active / focus 同理已在 controls.scss 统一，页面不再覆盖。 */
</style>
