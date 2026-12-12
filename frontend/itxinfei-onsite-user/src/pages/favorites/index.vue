<script lang="ts" setup>
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { getFavoriteList, getTherapistDetail, levelLabel, toggleFavorite } from '@/api/therapist'
import DemoBadge from '@/components/demo-badge.vue'
import EmptyState from '@/components/empty-state.vue'
import SkeletonList from '@/components/skeleton-list.vue'
import { useTokenStore } from '@/stores/token'
import { allowGuest } from '@/utils/guest'

defineOptions({ name: 'FavoritesPage' })

definePage({
  style: {
    navigationBarTitleText: '我的收藏',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端我的收藏
 * 1:1 复刻 docs/prototypes/c-favorites.html（结构 / 文案 / 素材）
 * 样式来源：c-favorites.html <style>（仅 body 底色）+ app.css 共享类
 * 图标：#i-heart 无同名文件 → i-heart-ink2.svg
 *
 * 数据：技师范组接 08 §2.9 `GET /api/v1/user/favorite/list`（真实收藏），
 * 技师详情（姓名 / 品类 / 评分）按 therapistId 逐条取技师域（后端不跨模块关联）；
 * 商户 / 服务两组后端无收藏接口（45 台账 O-87 口径），保留原型示例数据并标角标。
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

const tokenStore = useTokenStore()

/* ============ 商户 / 服务分组：原型示例数据（无接口） ============ */

interface FavoriteRow {
  label: string
  value: string
  valueClass?: string
  page: string
}

const merchants: FavoriteRow[] = [
  { label: '江城到家 · 汉阳店', value: '4.9 · 1.2km', page: 'c-merchant-detail.html' },
  { label: '康悦到家 · 江汉店', value: '4.6 · 3.4km', page: 'c-merchant-detail.html' },
  { label: '安馨家政 · 武昌店', value: '5.0 · 6.8km', page: 'c-merchant-detail.html' },
]

const services: FavoriteRow[] = [
  { label: '肩颈舒缓 60 分钟', value: '¥158', valueClass: 'num', page: 'c-service-detail.html' },
  { label: '深度保洁 3 小时', value: '¥269', valueClass: 'num', page: 'c-service-detail.html' },
]

/* ============ 技师分组：真实收藏（08 §2.9） ============ */

interface TherapistFavoriteRow {
  id: string
  label: string
  value: string
}

/** 未登录 / 接口不可用时的原型示例技师（与 order/list 同口径：演示态不阻断页面） */
const DEMO_THERAPISTS: TherapistFavoriteRow[] = [
  { id: 'T20260001', label: '李师傅 · 推拿', value: '4.9' },
  { id: 'T20260002', label: '王阿姨 · 保洁', value: '5.0' },
]

const favRows = ref<TherapistFavoriteRow[]>(DEMO_THERAPISTS)
const favLoading = ref(false)
/** true = 技师分组当前渲染的是原型示例数据 */
const favDemo = ref(true)
const favError = ref(false)
const removingId = ref('')

async function loadFavorites() {
  if (favLoading.value)
    return
  // 未登录直接展示示例数据，不等接口超时
  if (!tokenStore.hasLogin && !allowGuest()) {
    favDemo.value = true
    return
  }
  favLoading.value = true
  favError.value = false
  try {
    // 后端可能返回 null / 非数组（异常兜底），非数组一律按空列表处理
    const raw = await getFavoriteList({ hideErrorToast: true })
    const list = Array.isArray(raw) ? raw : []
    const details = await Promise.all(
      list.map(f => getTherapistDetail(f.therapistId).catch(() => null)),
    )
    favRows.value = list.map((f, i) => {
      const d = details[i]
      const kind = d?.tags?.[0] || levelLabel(d?.level) || '技师'
      return {
        id: f.therapistId,
        label: d?.name ? `${d.name} · ${kind}` : `技师 #${f.therapistId}`,
        value: d?.rating != null ? Number(d.rating).toFixed(1) : '',
      }
    })
    favDemo.value = false
  }
  catch (e) {
    console.error('加载收藏技师失败：', e)
    favRows.value = []
    favDemo.value = false
    favError.value = true
  }
  finally {
    favLoading.value = false
  }
}

onLoad(() => loadFavorites())

function goTherapist(id: string) {
  if (!/^\d+$/.test(id)) {
    // 演示数据不是真实技师 ID，避免详情页 404
    say('示例技师，接入真实收藏后可进详情')
    return
  }
  // source=4 复购（收藏回访进入，G4 足迹来源）
  uni.navigateTo({ url: `/pages/therapist/detail?id=${id}&source=4` })
}

function removeFavorite(row: TherapistFavoriteRow) {
  if (favDemo.value || removingId.value)
    return
  uni.showModal({
    title: '取消收藏',
    content: `确认取消收藏「${row.label}」？`,
    success: async (res) => {
      if (!res.confirm)
        return
      removingId.value = row.id
      try {
        const result = await toggleFavorite(row.id)
        if (result.favorited)
          throw new Error('取消收藏未生效')
        favRows.value = favRows.value.filter(item => item.id !== row.id)
        say('已取消收藏')
      }
      catch (e) {
        console.error('取消收藏失败：', e)
        say('取消收藏失败，请稍后重试')
      }
      finally {
        removingId.value = ''
      }
    },
  })
}

// data-page 目标页 → 已存在 src/pages/ 的路由；其余按原型占位提示
const PAGE_MAP: Record<string, string> = {
  'c-therapist-detail.html': '/pages/therapist/detail',
  'c-merchant-detail.html': '/pages/merchant/detail',
  'c-service-detail.html': '/pages/service/detail',
  'c-merchants.html': '/pages/merchant/list',
}

function go(page: string) {
  const url = PAGE_MAP[page]
  if (url) {
    uni.navigateTo({ url })
    return
  }
  say('页面开发中')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">我的收藏</text>
    <app-page-head title="我的收藏">
      <template #right>
        <view class="head-action" hover-class="press-hover" :hover-stay-time="80" @tap="go('c-merchants.html')">
          <image class="icon" src="/static/proto/icons/i-heart-ink2.svg" mode="aspectFit" />
          <text>逛逛</text>
        </view>
      </template>
    </app-page-head>

    <!-- 示例数据角标：技师分组未接真实收藏（或接口不可用）时提示，商户/服务分组始终为示例 -->
    <view class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">{{ favDemo ? '技师收藏展示原型示例数据，登录后可看真实收藏' : '商户 / 服务分组暂无收藏接口，展示原型示例数据' }}</text>
    </view>

    <view class="page-body" aria-label="我的收藏">
      <text class="sec-title">商户</text>
      <view class="list-group" aria-label="收藏的商户">
        <view
          v-for="row in merchants"
          :key="row.label"
          class="list-row"
          :data-page="row.page"
          hover-class="press-hover"
          :hover-stay-time="80"
          @tap="go(row.page)"
        >
          <text class="list-row__label">{{ row.label }}</text>
          <text class="list-row__value">{{ row.value }}</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="sec-title">技师</text>
      <SkeletonList v-if="favLoading" :rows="2" :cover="false" />
      <view v-else-if="favError" class="card stack stack--sm" role="alert">
        <text class="sm">收藏加载失败，请重试</text>
        <view class="btn btn--sm btn--quiet" role="button" tabindex="0" @tap="loadFavorites" @keydown.enter="loadFavorites" @keyup.space="loadFavorites">
          重试
        </view>
      </view>
      <EmptyState
        v-else-if="!favDemo && !favRows.length"
        icon="no-result"
        compact
        text="还没有收藏的技师"
        subtext="在技师详情页点收藏，就会出现在这里"
      />
      <view v-else class="list-group" aria-label="收藏的技师">
        <view
          v-for="row in favRows"
          :key="row.id"
          class="list-row"
          hover-class="press-hover"
          :hover-stay-time="80"
          @tap="goTherapist(row.id)"
        >
          <text class="list-row__label">{{ row.label }}</text>
          <text class="list-row__value">{{ row.value }}</text>
          <text v-if="!favDemo" class="list-row__value" role="button" tabindex="0" @tap.stop="removeFavorite(row)" @keydown.enter.stop="removeFavorite(row)" @keyup.space.stop="removeFavorite(row)">{{ removingId === row.id ? '处理中…' : '取消收藏' }}</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="sec-title">服务</text>
      <view class="list-group" aria-label="收藏的服务">
        <view
          v-for="row in services"
          :key="row.label"
          class="list-row"
          :data-page="row.page"
          hover-class="press-hover"
          :hover-stay-time="80"
          @tap="go(row.page)"
        >
          <text class="list-row__label">{{ row.label }}</text>
          <text class="list-row__value" :class="row.valueClass">{{ row.value }}</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="xs muted">点「取消收藏」可移除技师收藏；商户 / 服务收藏接口尚未开放。</text>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 点按反馈：列表行按下微缩 + 底色过渡，过渡走令牌，不裸写色值。
 * 入场：内容区加载即一次轻升（仅一次，不做滚动入场）。 */
@keyframes fav-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-body {
  animation: fav-rise var(--dur-long) var(--ease-out) both;
}

.list-row {
  transition:
    background-color var(--dur-micro) var(--ease-out),
    transform var(--dur-micro) var(--ease-out);

  &:active {
    background-color: var(--color-paper-2);
    transform: scale(0.985);
  }
}
</style>
