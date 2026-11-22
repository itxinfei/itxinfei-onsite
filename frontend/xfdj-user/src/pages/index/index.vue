<script lang="ts" setup>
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

const kkItems = [
  { name: '心飞骏卡', icon: '/static/proto/icons/kk-card-w.svg' },
  { name: '商户入驻', icon: '/static/proto/icons/kk-merchant-w.svg' },
  { name: '收藏商户', icon: '/static/proto/icons/kk-fav-w.svg' },
  { name: '我浏览过', icon: '/static/proto/icons/kk-history-w.svg' },
]

const catPeople = [
  { label: '保健', img: '/static/proto/avatars/tech-senior.jpg' },
  { label: '调理', img: '/static/proto/avatars/tech-care.jpg' },
]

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
    <!-- 通栏绿头：品牌 + 背书 + 剪影 + 功能金刚 -->
    <header class="hero">
      <view class="top__bar hero__aux">
        <view class="city" @tap="handleCity">
          <text>{{ cityName }}</text>
          <image class="icon" src="/static/proto/icons/i-06.svg" mode="aspectFit" />
        </view>
        <view class="brand">
          <image class="brand__logo" src="/static/proto/logo/图形标-白负形.png" mode="aspectFit" />
          <text class="wordmark">心飞到家</text>
        </view>
        <view class="top__actions">
          <view class="icon-btn" aria-label="消息通知" @tap="handleNotify">
            <image class="icon" src="/static/proto/icons/bell.svg" mode="aspectFit" />
            <text class="badge">3</text>
          </view>
          <view class="top__order is-live" @tap="handleOrder">
            <image class="icon" src="/static/proto/icons/order-phone.svg" mode="aspectFit" />
            <text>进行中</text>
          </view>
        </view>
      </view>

      <view class="search-entry hero__aux" @tap="handleSearch">
        <image class="search-entry__icon" src="/static/proto/icons/search.svg" mode="aspectFit" />
        <text class="search-entry__text">搜索技师、肩颈推拿或商圈</text>
        <view class="search-entry__near">
          <image class="icon" src="/static/proto/icons/i-65.svg" mode="aspectFit" />
          <text>附近</text>
        </view>
      </view>

      <view class="hero__intro">
        <image class="hero__city" src="/static/proto/icons/city-skyline.svg" mode="aspectFit" />
        <view class="hero__spokes">
          <view class="avatar">
            <image src="/static/proto/avatars/spokesperson.png" mode="aspectFit" />
          </view>
          <text class="spokes-text">漂亮姑娘·为自己代言</text>
        </view>
        <view class="hero__title">
          <text class="h1">心飞到家</text>
          <text class="slogan">专业推拿 · 就在心飞</text>
        </view>
        <view class="hero__proof">
          <view class="proof-pill">
            <text>已覆盖全城 </text>
            <text class="b">30+</text>
            <text> 服务片区</text>
          </view>
          <view class="proof-row">
            <text>注册用户超 </text>
            <text class="b">1.2 万人</text>
          </view>
          <view class="proof-row">
            <text>认证技师 </text>
            <text class="b">800+</text>
            <text> 位</text>
          </view>
        </view>
      </view>

      <view class="hero__kk">
        <view
          v-for="item in kkItems"
          :key="item.name"
          class="hkk hkk--soon"
          @tap="handleKk"
        >
          <image class="hkk__icon" :src="item.icon" mode="aspectFit" />
          <text class="hkk__name">{{ item.name }}</text>
        </view>
      </view>
    </header>

    <!-- 分类双栏：保健调理入口 + 心飞公益 -->
    <view class="cat-grid">
      <view class="cat-card cat-card--green" @tap="handleCatMore">
        <view class="cat-card__head">
          <text class="h2">保健调理</text>
          <text class="cat-card__more">全部 ›</text>
        </view>
        <view class="cat-card__people">
          <view v-for="p in catPeople" :key="p.label" class="cat-person">
            <image :src="p.img" mode="aspectFill" />
            <text class="i">{{ p.label }}</text>
          </view>
        </view>
      </view>
      <view class="cat-card cat-card--pink" @tap="handlePublic">
        <view class="cat-card__head">
          <text class="h2">心飞公益</text>
        </view>
        <view class="p">
          <text>情系心飞</text>
          <text>爱在行动</text>
        </view>
        <text class="cat-card__cta">前往查看 ›</text>
        <image class="cat-card__img" src="/static/proto/public/public-girl-wide.jpg" mode="aspectFill" />
      </view>
    </view>

    <!-- 新人专享大礼包 -->
    <view class="gift">
      <view class="gift__head">
        <image class="gift__icon" src="/static/proto/icons/gift-icon.svg" mode="aspectFit" />
        <view class="gift__title">
          <text>新人专享 </text>
          <text class="b">· 大礼包</text>
        </view>
        <text class="gift__more link-more link-more--warm" @tap="handleCoupon">更多优惠券 ›</text>
      </view>
      <view class="gift__coupons">
        <view v-for="amount in coupons" :key="amount" class="coupon">
          <view class="coupon__amount">
            <text class="small">¥</text>
            <text>{{ amount }}</text>
          </view>
          <text class="coupon__name">现金券</text>
          <view class="coupon__use" @tap="handleCoupon">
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
        <view
          v-for="d in deals"
          :key="d.name"
          class="proj-row"
          @tap="openSheet(d)"
        >
          <view class="proj-row__cover">
            <image :src="d.cover" mode="aspectFill" />
          </view>
          <view class="proj-row__body">
            <view class="proj-row__top">
              <text class="proj-row__name">{{ d.name }}</text>
              <text class="tag tag--brand">{{ d.tag }}</text>
              <text class="proj-row__count">{{ d.count }}</text>
            </view>
            <text class="proj-row__tagline">{{ d.tagline }}</text>
            <view class="proj-row__foot">
              <view class="proj-row__price">
                <text class="b">¥{{ d.price }}</text>
                <text class="s">¥{{ d.orig }}</text>
                <text class="dur">{{ d.durText }}</text>
              </view>
              <view class="btn btn--primary btn--sm" @tap.stop="openSheet(d)">
                去预约
              </view>
            </view>
          </view>
        </view>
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
        <view class="sheet__close" aria-label="关闭" @tap="closeSheet">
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
        <view class="btn btn--primary" @tap="confirmBook">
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
        <view class="btn btn--primary" @tap="closeSheet">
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

/* ============ 通栏绿头 ============ */
.hero {
  position: relative;
  /* 状态栏避让：custom 导航绿头从屏幕顶开始，口径同技师端 hero */
  padding: calc(env(safe-area-inset-top) + var(--space-md)) var(--page-gutter) 0;
  overflow: hidden;
  color: var(--color-ink-inverse);
  background: var(--color-accent-gradient);
  border-radius: 0 0 50% 50% / 0 0 9px 9px;
}

/* 真机首屏折叠顶部 3 秒区（原型口径，恢复时删此行） */
.hero .top__bar.hero__aux {
  display: none;
}

.top__bar {
  position: relative;
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.city {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  padding: var(--space-2xs) var(--space-xs);
  margin-left: calc(-1 * var(--space-xs));
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink-inverse);

  .icon {
    width: 12px;
    height: 12px;
  }
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);

  .brand__logo {
    width: 26px;
    height: 26px;
    border-radius: var(--radius-xs);
  }

  .wordmark {
    font-size: var(--text-md);
    font-weight: 700;
    letter-spacing: 0.04em;
    color: var(--color-ink-inverse);
  }
}

.top__actions {
  display: flex;
  align-items: center;
  gap: var(--space-3xs);
  margin-left: auto;
}

.icon-btn {
  position: relative;
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;

  .icon {
    width: 21px;
    height: 21px;
  }
}

.badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 var(--space-2xs);
  font-size: var(--text-2xs);
  font-weight: 600;
  line-height: 1;
  color: var(--color-ink-inverse);
  background: var(--color-alert-strong);
  border-radius: var(--radius-pill);
}

.icon-btn .badge {
  position: absolute;
  top: var(--space-2xs);
  right: var(--space-2xs);
}

.top__order {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  height: 38px;
  padding: 0 var(--space-xs);
  font-size: var(--text-sm);
  /* 裸 oklch 收敛（54 U-P1-2）：白 92% → color-mix，与项目 oklab 口径一致 */
  color: color-mix(in oklab, var(--color-paper) 92%, transparent);
  border-radius: var(--radius-pill);

  .icon {
    width: 18px;
    height: 18px;
  }

  &.is-live {
    color: var(--color-accent-ink);
    background: color-mix(in oklab, var(--color-paper) 92%, transparent);
  }
}

/* 搜索框（压在绿头下缘，app.css .search-entry） */
.hero .search-entry {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  min-height: var(--control-h);
  padding: 0 var(--space-sm);
  margin: var(--space-sm) 0 0;
  font-size: var(--text-md);
  color: var(--color-muted);
  background: var(--color-paper);
  border-radius: var(--radius-pill);

  .search-entry__icon {
    flex: none;
    width: var(--icon-sm);
    height: var(--icon-sm);
  }

  .search-entry__text {
    flex: 1;
  }

  .search-entry__near {
    display: inline-flex;
    align-items: center;
    gap: var(--space-2xs);
    margin-left: auto;
    font-size: var(--text-xs);
    font-weight: 600;
    color: var(--color-accent-ink);

    /* 原型 .search-entry svg 统一 --icon-sm（16），覆盖 <svg width=12> 属性值；
     * 写 12 会让「附近」胶囊窄 4px（实测 40 vs 44） */
    .icon {
      width: var(--icon-sm);
      height: var(--icon-sm);
    }
  }
}

/* 品牌心智 + 数据背书 */
.hero__intro {
  position: relative;
  margin-top: var(--geo-hero-intro-gap);
}

.hero__title {
  position: relative;
  z-index: 1;
  display: flex;
  flex-wrap: nowrap;
  align-items: baseline;
  gap: 3px;

  .h1 {
    font-family: var(--font-display);
    font-size: var(--text-xl);
    font-weight: 900;
    line-height: 0.95;
    letter-spacing: -0.035em;
    white-space: nowrap;
  }

  .slogan {
    font-size: var(--text-2xs);
    color: color-mix(in oklab, var(--color-paper) 88%, transparent);
    white-space: nowrap;
  }
}

.hero__proof {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  width: 156px;
  margin: var(--geo-proof-gap) auto 0;
}

.hero__city {
  position: absolute;
  top: 38px;
  left: var(--space-2xs);
  z-index: 0;
  width: 152px;
  height: 52px;
  pointer-events: none;
}

.hero__spokes {
  position: absolute;
  top: -3px;
  right: 0;
  z-index: 1;
  display: flex;
  align-items: flex-end;
  gap: 3px;

  .avatar {
    width: 85px;
    height: 105px;
    overflow: hidden;
    background: transparent;
    border-radius: 0;

    /* 原型 .avatar img = contain + top center；uni-image 内部 div 默认
     * background-position: center center，需一并穿透覆盖，否则人像垂直居中、
     * 头部落点与原型不一致。 */
    :deep(uni-image) {
      width: 100%;
      height: 100%;
      object-fit: contain;
      object-position: top center;
    }

    :deep(uni-image > div) {
      /* 该 div 的 background-position 是 uni-image 内联写入的，外部规则需 !important 覆盖 */
      background-position: top center !important;
    }

    :deep(uni-image img) {
      object-fit: contain;
      object-position: top center;
    }
  }

  .spokes-text {
    font-size: var(--text-2xs);
    line-height: 1.3;
    color: color-mix(in oklab, var(--color-paper) 72%, transparent);
    letter-spacing: 0.04em;
    writing-mode: vertical-rl;
  }
}

.proof-row {
  display: flex;
  align-items: center;
  gap: var(--space-3xs);
  font-size: var(--text-md);
  line-height: 1.05;
  color: color-mix(in oklab, var(--color-paper) 96%, transparent);
  text-shadow: 0 1px 3px color-mix(in oklab, var(--color-ink) 55%, transparent);
  white-space: nowrap;

  .b {
    font-family: var(--font-num);
    font-size: var(--text-base);
    font-weight: 800;
    color: var(--color-paper);
  }
}

.proof-pill {
  display: inline-flex;
  flex: none;
  align-items: center;
  justify-content: center;
  gap: var(--space-3xs);
  height: 20px;
  padding: 0 var(--space-xs);
  font-size: var(--text-2xs);
  font-weight: 700;
  color: var(--color-accent-ink);
  white-space: nowrap;
  background: var(--glass-bg-strong);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-pill);
  -webkit-backdrop-filter: blur(var(--glass-blur));
  backdrop-filter: blur(var(--glass-blur));
  box-shadow: 0 2px 8px -4px color-mix(in oklab, var(--color-ink) 22%, transparent);

  .b {
    font-family: var(--font-num);
    color: var(--color-alert-strong);
  }
}

/* 服务金刚（苹果式磨砂玻璃卡片嵌于绿头下缘，对齐心飞真机/原型 c-home.html） */
.hero__kk {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0;
  padding: 7px 7px 6px;
  margin: var(--space-tight) 0 0;
  background: var(--color-hero-glass);
  border-radius: 10px 10px 0 0;
  -webkit-backdrop-filter: blur(var(--glass-blur)) saturate(1.15);
  backdrop-filter: blur(var(--glass-blur)) saturate(1.15);
  box-shadow: 0 6px 14px var(--color-hero-shadow);

  /* 上 + 左 + 右 1px 边框：圆角色条沿 10px 圆角连续，底部由绿头弧线裁断 */
  &::before {
    content: '';
    position: absolute;
    inset: 0;
    z-index: 3;
    padding: 1px 1px 0;
    border-radius: 10px 10px 0 0;
    background: var(--color-hero-edge);
    -webkit-mask:
      linear-gradient(#000 0 0) content-box,
      linear-gradient(#000 0 0);
    -webkit-mask-composite: xor;
    mask:
      linear-gradient(#000 0 0) content-box,
      linear-gradient(#000 0 0);
    mask-composite: exclude;
    pointer-events: none;
  }
}

.hkk {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-tight);
  /* 原型是 <button>，UA 默认内边距 1px 6px（实测 .hkk 高 48 = 1+28+6+12+1）
   * vue 用 view 无内边距只有 46，补回使 .hero__kk 高度 61 与原型一致 */
  padding: 1px 6px;
  min-width: 0;
  text-align: center;

  .hkk__icon {
    width: 28px;
    height: 28px;
  }

  .hkk__name {
    font-size: var(--text-xs);
    line-height: 1;
    white-space: nowrap;
  }
}

/* ============ 分类双栏卡 ============ */
.cat-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-sm);
  padding: 0 var(--page-gutter);
  margin-top: var(--geo-section-gap);
}

.cat-card {
  position: relative;
  height: var(--geo-cat-card-h);
  padding: 9px 11px var(--space-xs);
  overflow: hidden;
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);

  &--green {
    background: var(--color-cat-green);
  }

  &--pink {
    background: var(--color-cat-pink);
  }

  .h2 {
    position: relative;
    z-index: 2;
    font-family: var(--font-display);
    font-size: var(--text-base);
    /* 行高走全局 .h2（--leading-tight），原型 16×1.18=18.88 */
    font-weight: 800;
    color: var(--color-ink-deep);
  }
}

.cat-card__head {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: var(--space-tight);
}

.cat-card__more {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-accent-ink);
  white-space: nowrap;
}

.cat-card__people {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-xs);
}

.cat-person {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);

  image {
    width: 100%;
    height: 46px;
    border: 1px solid var(--avatar-ring);
    border-radius: var(--radius-xs);
  }

  .i {
    font-size: var(--text-sm);
    color: var(--color-ink);
  }
}

.cat-card .p {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  margin-top: var(--space-tight);
  font-size: var(--text-sm);
  line-height: 1.4;
  color: var(--color-ink-2);
}

.cat-card__cta {
  position: relative;
  z-index: 2;
  display: inline-flex;
  align-items: center;
  padding: 5px var(--space-sm);
  margin-top: 7px;
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-paper);
  background: var(--color-alert);
  border-radius: var(--radius-pill);
}

.cat-card__img {
  position: absolute;
  inset: 0;
  z-index: 0;
  width: 100%;
  height: 100%;
}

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
  box-shadow: 0 0 0 1px #fff;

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

/* ── 共享按钮 / 标签（app.css 原语） ── */
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-xs);
  min-height: 36px;
  padding: 0 var(--space-md);
  font-size: var(--text-md);
  font-weight: 500;
  line-height: 1;
  color: var(--color-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-sm);
}

.btn--primary {
  font-weight: 600;
  color: var(--color-on-accent);
  background: var(--color-accent);
  border-color: var(--color-accent);
  box-shadow: var(--shadow-btn);
}

.btn--sm {
  min-height: 30px;
  padding: 0 var(--space-sm);
  font-size: var(--text-sm);
}

.proj-row__foot .btn {
  flex: none;
  width: 72px;
  min-height: 34px;
  padding: 0;
  margin-left: auto;
  font-size: var(--text-sm);
  font-weight: 600;
  background: var(--color-cta-grad);
  border: 0;
  border-radius: var(--radius-sm);
}

.tag {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  padding: var(--space-3xs) var(--space-xs);
  font-size: var(--text-2xs);
  font-weight: 500;
  line-height: 1.5;
  white-space: nowrap;
  background: var(--color-paper-2);
  border-radius: var(--radius-xs);
}

.tag--brand {
  color: var(--color-tag-brand);
  background: var(--color-accent-soft);
}

/* ── 链接 ── */
.link-more {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-accent-deep);
  white-space: nowrap;

  &--warm {
    color: var(--color-alert-strong);
  }
}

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
 * 入场：首页各区块加载即错峰轻升（仅一次）。
 * 点按反馈：金刚区、搜索入口、分类卡、按钮按下微缩，过渡走令牌。 */
@keyframes idx-rise {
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
.app > .hero__aux {
  animation: idx-rise var(--dur-long) var(--ease-out) both;
}

.app > section:nth-of-type(1) {
  animation-delay: 0ms;
}
.app > section:nth-of-type(2) {
  animation-delay: 50ms;
}
.app > section:nth-of-type(3) {
  animation-delay: 100ms;
}
.app > section:nth-of-type(4) {
  animation-delay: 150ms;
}

.icon-btn,
.search-entry,
.link-more {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    background-color: var(--color-paper-2);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.96);
  }
}

.cat-card {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-lift);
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

.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    transform: translateY(-1px);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.96);
  }

  &--primary:hover {
    box-shadow: var(--shadow-btn);
  }

  &--primary:active {
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
