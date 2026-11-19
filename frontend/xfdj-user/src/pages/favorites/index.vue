<script lang="ts" setup>
import { ref } from 'vue'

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
 * ============================================================ */

const toast = ref({ visible: false, text: '' })
let timer: ReturnType<typeof setTimeout> | undefined

function say(msg: string) {
  toast.value = { visible: true, text: msg }
  if (timer)
    clearTimeout(timer)
  timer = setTimeout(() => {
    toast.value.visible = false
  }, 1900)
}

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

const therapists: FavoriteRow[] = [
  { label: '李师傅 · 推拿', value: '4.9', page: 'c-therapist-detail.html' },
  { label: '王阿姨 · 保洁', value: '5.0', page: 'c-therapist-detail.html' },
]

const services: FavoriteRow[] = [
  { label: '肩颈舒缓 60 分钟', value: '¥158', valueClass: 'num', page: 'c-service-detail.html' },
  { label: '深度保洁 3 小时', value: '¥269', valueClass: 'num', page: 'c-service-detail.html' },
]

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
    <view class="page-head">
      <view class="head-row">
        <view class="head-back" @tap="say('返回上一页')">
          <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
        </view>
        <text class="head-title">我的收藏</text>
        <view class="head-action" @tap="go('c-merchants.html')">
          <image class="icon" src="/static/proto/icons/i-heart-ink2.svg" mode="aspectFit" />
          <text>逛逛</text>
        </view>
      </view>
    </view>

    <view class="page-body" aria-label="我的收藏">
      <text class="sec-title">商户</text>
      <view class="list-group" aria-label="收藏的商户">
        <view
          v-for="row in merchants"
          :key="row.label"
          class="list-row"
          :data-page="row.page"
          @tap="go(row.page)"
        >
          <text class="list-row__label">{{ row.label }}</text>
          <text class="list-row__value">{{ row.value }}</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="sec-title">技师</text>
      <view class="list-group" aria-label="收藏的技师">
        <view
          v-for="row in therapists"
          :key="row.label"
          class="list-row"
          :data-page="row.page"
          @tap="go(row.page)"
        >
          <text class="list-row__label">{{ row.label }}</text>
          <text class="list-row__value">{{ row.value }}</text>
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
          @tap="go(row.page)"
        >
          <text class="list-row__label">{{ row.label }}</text>
          <text class="list-row__value" :class="row.valueClass">{{ row.value }}</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="xs muted">左滑或长按可取消收藏（08 user/favorite/toggle）；商户下架后自动从列表移除。</text>
    </view>

    <view class="toast" :class="{ 'is-on': toast.visible }">
      {{ toast.text }}
    </view>
  </view>
</template>
