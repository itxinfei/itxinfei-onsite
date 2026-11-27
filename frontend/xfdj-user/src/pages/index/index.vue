<script lang="ts" setup>
import DealCard from '@/components/deal-card.vue'
import HomeHero from './_components/home-hero.vue'
import IndexCatSplit from './_components/cat-split.vue'
import BookingSheet from './_components/booking-sheet.vue'
import GiftPack from './_components/gift-pack.vue'
import type { IDeal } from './_components/types'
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
const loading = ref(false)
const loadError = ref(false)

const cityName = computed(() => cities.value[0]?.cityName || '武汉')

async function loadHomeData() {
  if (loading.value)
    return
  loading.value = true
  loadError.value = false
  try {
    const [bannerRes, categoryRes, cityRes, recommendRes] = await Promise.allSettled([
      getBanners(),
      getCategories(),
      getCities(),
      getRecommend(),
    ])
    const results = [bannerRes, categoryRes, cityRes, recommendRes]
    if (bannerRes.status === 'fulfilled')
      banners.value = bannerRes.value
    if (categoryRes.status === 'fulfilled')
      categories.value = categoryRes.value
    if (cityRes.status === 'fulfilled')
      cities.value = cityRes.value
    if (recommendRes.status === 'fulfilled')
      recommendTherapists.value = recommendRes.value.therapists
    loadError.value = results.some(r => r.status === 'rejected')

    const cityId = cities.value[0]?.cityId
    if (cityId) {
      try {
        const reviewRes = await getReviewFeed(cityId)
        reviewList.value = reviewRes.list
      }
      catch {
        loadError.value = true
      }
    }
  }
  finally {
    loading.value = false
  }
}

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

/* ============ 预约弹层（选择/合计/成功态都在 _components/booking-sheet.vue） ============ */
const sheetOpen = ref(false)
const current = ref<IDeal>(deals.value[0])

function openSheet(deal: IDeal) {
  current.value = deal
  sheetOpen.value = true
}

function closeSheet() {
  sheetOpen.value = false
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

    <!-- 新人专享大礼包（子组件 gift-pack） -->
    <GiftPack @coupon="handleCoupon" />

    <view v-if="loading" class="home-status" role="status" aria-live="polite">
      正在更新首页内容…
    </view>
    <view v-else-if="loadError" class="home-status" role="alert">
      <text>部分内容加载失败，请重试。</text>
      <button class="link-more" @click="loadHomeData">
        重新加载
      </button>
    </view>

    <!-- 推荐项目：全宽横卡列表 -->
    <view class="section deal-section" aria-labelledby="deals-title">
      <view class="sec-head">
        <text id="deals-title" class="h2">推荐项目</text>
        <text class="sec-head__count">{{ deals.length }} 项</text>
      </view>
      <view class="proj-list proj-list--bleed proj-list--flush">
        <DealCard
          v-for="d in deals"
          :key="d.name"
          :deal="d"
          hover-class="press-hover"
          :hover-stay-time="80"
          @tap="openSheet(d)"
        />
      </view>
    </view>

    <!-- 预约弹层（子组件 booking-sheet：内部自管时长/时间/合计/成功态） -->
    <BookingSheet :visible="sheetOpen" :deal="current" @close="closeSheet" />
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

/* 新人礼包券条（.gift / .coupon 段）已拆到 _components/gift-pack.vue。 */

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
  padding-left: 0;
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

.home-status {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-xs);
  margin: var(--space-sm) var(--page-gutter) 0;
  color: var(--color-muted);
  font-size: var(--text-xs);
}

.sec-head__count {
  color: var(--color-muted);
  font-size: var(--text-xs);
}

/* 共享按钮 / 标签 / 轻链接（.btn / .btn--primary / .btn--sm / .proj-row__foot .btn /
   .tag / .tag--brand / .link-more）已由 controls.scss 与 app-shell.scss 承载，
   页面不再复制一份。原页面版 .btn--primary 用的 --shadow-btn 已回填到 controls.scss。 */

/* .tag / .tag--brand / .link-more / .link-more--warm 同样由全局承载，页面不再覆盖。 */

/* 预约弹层的 .sheet-scrim / .sheet / .sheet__* 段已拆到 _components/booking-sheet.vue。 */

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：首页各区块加载即错峰轻升（仅一次），keyframes 见全局 app-shell.scss。
 * 点按反馈：金刚区、搜索入口、分类卡、按钮按下微缩，过渡走令牌。 */
/* 前三块（hero 0ms / cat-grid 50ms / gift 100ms）已随各自子组件入场，
 * 页面只剩推荐项目这一块：150ms。keyframes idx-rise 定义在全局 app-shell.scss。 */
.deal-section {
  animation: idx-rise var(--dur-long) var(--ease-out) both;
  animation-delay: 150ms;
}

@media (prefers-reduced-motion: reduce) {
  /* 减弱动态效果时取消位移入场（子组件各自的降级写在各自文件里） */
  .deal-section {
    animation: none;
  }
}

/* 金刚区 / 搜索入口 / 轻链接 / 按钮的 hover·active·focus 已上收
   src/style/controls.scss「交互反馈统一口径」，页面不再重定义共享组件。 */

/* 分类卡的悬停/按压反馈随组件走，见 _components/cat-split.vue。 */

/* .btn 的 hover / active / focus 同理已在 controls.scss 统一，页面不再覆盖。 */
</style>
