<script lang="ts" setup>
import FgTabbar from '@/tabbar/index.vue'
import { computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useTokenStore } from '@/stores/token'
import { useUserStore } from '@/stores/user'
import MineHead from './_components/mine-head.vue'
import AssetRow from './_components/asset-row.vue'
import OrderEntry from './_components/order-entry.vue'
import FnRow from './_components/fn-row.vue'
import NewsCard from './_components/news-card.vue'
import AppBanner from './_components/app-banner.vue'
import GuaranteeNote from './_components/guarantee-note.vue'

defineOptions({ name: 'Me' })

definePage({
  style: {
    navigationBarTitleText: '我的',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端我的
 * 1:1 复刻 docs/prototypes/c-mine.html（结构 / 文案 / 素材）
 * 资料头 / 资产双卡 / 订单卡 / 功能三栏 / 快讯 / APP banner / 保障背书
 * 已拆到 ./_components/，页面只做数据注入与跳转。
 * ============================================================ */

const tokenStore = useTokenStore()
const userStore = useUserStore()

const isLoggedIn = computed(() => tokenStore.hasLogin)
const userInfo = computed(() => userStore.userInfo)
// 昵称：未登录用原型占位文案（c-mine.html「用户_4S6N13」），登录后取真实昵称
const nickname = computed(() => (isLoggedIn.value && userInfo.value?.nickname) || '用户_4S6N13')

// 已登录时刷新个人资料（08 §2.9 GET /api/v1/user/profile）
onShow(() => {
  if (tokenStore.hasLogin) {
    userStore.fetchUserInfo().catch(() => {})
  }
})

function toast(title: string) {
  uni.showToast({ title, icon: 'none' })
}

function handleAvatarTap() {
  if (!isLoggedIn.value) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  // 已登录 → 个人信息页维护头像 / 昵称（30 §9.1.1；本页不做内联上传）
  uni.navigateTo({ url: '/pages/profile/index' })
}

function handleService() {
  // M1 客服入口置灰（35 #23 / 05 §7）
  toast('在线客服暂未开放，后续版本接入')
}

function handleSettings() {
  uni.navigateTo({ url: '/pages/settings/index' })
}

function handleAssetMore() {
  toast('券包一期不做，视觉占位')
}

function handleCouponUse() {
  toast('去使用跳转券包（一期占位）')
}

function toggleBalance() {
  toast('余额隐藏切换')
}

function handleTopup() {
  toast('会员储值卡一期不做，占位')
}

function goOrderList(query?: string) {
  uni.navigateTo({ url: `/pages/order/list${query ? `?tab=${query}` : ''}` })
}

function goHome() {
  uni.switchTab({ url: '/pages/index/index' })
}

const FN_ROUTES: Record<string, string> = {
  favorites: '/pages/favorites/index',
  footprint: '/pages/footprint/index',
  complaint: '/pages/complaint/index',
  merchants: '/pages/merchant/list',
  discover: '/pages/discover/index',
}

function handleFn(page: string) {
  const url = FN_ROUTES[page]
  if (url) {
    if (page === 'discover')
      uni.switchTab({ url })
    else
      uni.navigateTo({ url })
    return
  }
  toast(`${page}页面开发中`)
}
</script>

<template>
  <view class="app">
    <FgTabbar />
    <!-- 无障碍标题：与原型 c-mine.html 的 H1.vi 对齐（视觉隐藏，仅读屏可见） -->
    <text class="visually-hidden">我的</text>

    <MineHead
      :nickname="nickname"
      :avatar="userInfo?.avatar"
      @avatar="handleAvatarTap"
      @service="handleService"
      @settings="handleSettings"
    />

    <AssetRow
      @coupon-more="handleAssetMore"
      @coupon-use="handleCouponUse"
      @toggle-balance="toggleBalance"
      @topup="handleTopup"
    />

    <OrderEntry
      @more="goOrderList()"
      @state="goOrderList"
      @home="goHome"
    />

    <FnRow @select="handleFn" />

    <NewsCard @tap="toast('城市开通快讯详情在后续版本开放')" />

    <AppBanner />

    <GuaranteeNote />
  </view>
</template>
