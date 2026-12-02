<script lang="ts" setup>
import FgTabbar from '@/tabbar/index.vue'
import DealCard from '@/components/deal-card.vue'
import HomeHero from './_components/home-hero.vue'
import IndexCatSplit from './_components/cat-split.vue'
import SceneSlots from './_components/scene-slots.vue'
import type { IDeal } from './_components/types'
import { computed, ref } from 'vue'
import { onLoad, onPullDownRefresh } from '@dcloudio/uni-app'
import { getBanners, getCategories, getCities, getHomeOperationSlots, getRecommend, getReviewFeed } from '@/api/home'
import { fenToYuan, getServiceList } from '@/api/service'
import { clearPendingTherapistTag, queueTherapistTag, therapistTagFromRoute } from '@/utils/therapist-route'
import type { IBanner, ICategoryNode, ICity, IKingkongSlot, IRecommendTherapist, IReviewFeedItem, ISceneSlot } from '@/api/types/home'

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
 * 结构复用首页共享组件；推荐项目和城市统计均来自已登记接口。
 * ============================================================ */

/* ============ API 数据层（08 §2.2） ============ */
const banners = ref<IBanner[]>([])
const categories = ref<ICategoryNode[]>([])
const cities = ref<ICity[]>([])
const recommendTherapists = ref<IRecommendTherapist[]>([])
const reviewList = ref<IReviewFeedItem[]>([])
const loading = ref(false)
const loadError = ref(false)
const deals = ref<IDeal[]>([])
const serviceLoaded = ref(false)
const serviceError = ref(false)
const kingkongSlots = ref<IKingkongSlot[]>([])
const sceneSlots = ref<ISceneSlot[]>([])
const slotsLoading = ref(false)
const slotsError = ref(false)
let slotsRequestId = 0

const cityName = computed(() => cities.value[0]?.cityName || '武汉')
const merchantCount = computed(() => cities.value[0]?.merchantCount)
const therapistCount = computed(() => cities.value[0]?.therapistCount)

async function loadOperationSlots() {
  const requestId = ++slotsRequestId
  slotsLoading.value = true
  slotsError.value = false
  try {
    const result = await getHomeOperationSlots()
    if (requestId !== slotsRequestId)
      return
    kingkongSlots.value = Array.isArray(result?.kingkongSlots) ? result.kingkongSlots : []
    sceneSlots.value = Array.isArray(result?.sceneSlots) ? result.sceneSlots : []
  }
  catch {
    if (requestId === slotsRequestId)
      slotsError.value = true
  }
  finally {
    if (requestId === slotsRequestId)
      slotsLoading.value = false
  }
}

async function loadHomeData() {
  if (loading.value)
    return
  loading.value = true
  loadError.value = false
  loadOperationSlots()
  try {
    const [bannerRes, categoryRes, cityRes, recommendRes, serviceRes] = await Promise.allSettled([
      getBanners(),
      getCategories(),
      getCities(),
      getRecommend(),
      getServiceList(),
    ])
    const results = [bannerRes, categoryRes, cityRes, recommendRes, serviceRes]
    if (bannerRes.status === 'fulfilled')
      banners.value = bannerRes.value ?? []
    if (categoryRes.status === 'fulfilled')
      categories.value = categoryRes.value ?? []
    if (cityRes.status === 'fulfilled')
      cities.value = cityRes.value ?? []
    if (recommendRes.status === 'fulfilled')
      recommendTherapists.value = recommendRes.value?.therapists ?? []
    if (serviceRes.status === 'fulfilled') {
      // 后端可能返回 null / 空对象（限额或异常兜底），非数组时按空处理，避免整页崩
      const list = Array.isArray(serviceRes.value) ? serviceRes.value : []
      deals.value = list.map(item => ({
        id: item.id,
        name: item.name,
        tag: item.tags?.[0],
        price: fenToYuan(item.price),
        orig: item.originalPrice ? fenToYuan(item.originalPrice) : undefined,
        dur: item.durationMin,
        durText: `${item.durationMin}分钟`,
        cover: item.coverImage || undefined,
      }))
      serviceLoaded.value = true
      serviceError.value = false
    }
    else {
      serviceError.value = true
    }
    loadError.value = results.some(r => r.status === 'rejected')

    const cityId = cities.value[0]?.cityId
    if (cityId) {
      try {
        const reviewRes = await getReviewFeed(cityId)
        reviewList.value = reviewRes?.list ?? []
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
  uni.navigateTo({ url: '/pages/order/list' })
}
function openOperationSlot(slot: IKingkongSlot | ISceneSlot) {
  const tag = therapistTagFromRoute(slot.route)
  if (!tag) {
    uni.showToast({ title: '该入口暂未开放', icon: 'none' })
    return
  }
  try {
    queueTherapistTag(tag)
  }
  catch {
    uni.showToast({ title: '入口信息保存失败，请重试', icon: 'none' })
    return
  }
  uni.switchTab({
    url: '/pages/therapist/list',
    fail() {
      clearPendingTherapistTag(tag)
      uni.showToast({ title: '页面打开失败，请重试', icon: 'none' })
    },
  })
}
function handleCatMore() {
  uni.switchTab({ url: '/pages/therapist/list' })
}
function handlePublic() {
  uni.showToast({ title: '心飞公益即将上线', icon: 'none' })
}

function openDeal(deal: IDeal) {
  if (!deal.id) {
    uni.showToast({ title: '项目信息不完整', icon: 'none' })
    return
  }
  // source=2 运营位（首页推荐位进入，G4 足迹来源）
  uni.navigateTo({ url: `/pages/service/detail?id=${deal.id}&source=2` })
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
    <FgTabbar />
    <!-- 通栏绿头：品牌 + 背书 + 剪影 + 功能金刚（子组件 home-hero） -->
    <HomeHero
      :city-name="cityName"
      :merchant-count="merchantCount"
      :therapist-count="therapistCount"
      :kingkong-slots="kingkongSlots"
      :slots-loading="slotsLoading"
      :slots-error="slotsError"
      @city="handleCity"
      @notify="handleNotify"
      @order="handleOrder"
      @search="handleSearch"
      @pick="openOperationSlot"
      @retry-slots="loadOperationSlots"
    />

    <SceneSlots
      :slots="sceneSlots"
      :loading="slotsLoading"
      :error="slotsError"
      @pick="openOperationSlot"
      @retry="loadOperationSlots"
    />

    <!-- 分类双栏：保健调理入口 + 心飞公益（子组件 cat-split） -->
    <IndexCatSplit @more="handleCatMore" @public="handlePublic" />

    <view v-if="loading" class="home-status" role="status" aria-live="polite">
      正在更新首页内容…
    </view>
    <view v-else-if="loadError && !serviceError" class="home-status home-status--stack" role="alert">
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
      <view v-if="serviceError && deals.length === 0" class="home-status home-status--stack" role="alert">
        <text>项目加载失败，请重试。</text>
        <button class="link-more" @click="loadHomeData">
          重新加载
        </button>
      </view>
      <view v-else-if="serviceLoaded && deals.length === 0" class="home-status" role="status">
        暂无可预约项目
      </view>
      <view v-else class="proj-list proj-list--bleed proj-list--flush">
        <DealCard
          v-for="d in deals"
          :key="d.id"
          :deal="d"
          @select="openDeal(d)"
        />
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* ============================================================
 * 首页布局与共享组件适配；项目卡结构见 components/deal-card.vue。
 * ============================================================ */

/* ── 移动壳 .app 已收敛到全局 style/app-shell.scss ── */

/* 绿头（.hero 段）已拆到 _components/home-hero.vue，
 * 分类双栏（.cat-grid / .cat-card 段）已拆到 _components/cat-split.vue，
 * 页面不再重复定义这两块的类。 */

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

  &--stack {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--space-2xs);
  }
}

.sec-head__count {
  color: var(--color-muted);
  font-size: var(--text-xs);
}

/* 共享按钮 / 标签 / 轻链接（.btn / .btn--primary / .btn--sm / .proj-row__foot .btn /
   .tag / .tag--brand / .link-more）已由 controls.scss 与 app-shell.scss 承载，
   页面不再复制一份。原页面版 .btn--primary 用的 --shadow-btn 已回填到 controls.scss。 */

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
