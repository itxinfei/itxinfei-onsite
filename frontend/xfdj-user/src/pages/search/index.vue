<script lang="ts" setup>
/**
 * 心飞到家 · C 端搜索页
 * 1:1 复刻 docs/prototypes/c-search.html
 * 结构：返回顶栏「搜索」→ 搜索框 → 最近搜索 / 热门搜索标签组 → 猜你想搜列表
 * 依赖 08 user/therapist/search、user/service/list（M1 占位：回车/标签先 toast）
 */
import { ref } from 'vue'

defineOptions({ name: 'SearchIndexPage' })

definePage({
  style: {
    // 自绘页头（page-head），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '搜索',
  },
})

/* ============ 搜索词与中文输入组合态 ============ */
const keyword = ref('')
// 中文输入法候选确认也会触发 Enter，需跳过，避免误提交空搜索
const composing = ref(false)

/* ============ 轻提示 ============ */
const toast = ref({ visible: false, text: '' })
let timer: ReturnType<typeof setTimeout> | undefined

function say(msg: string) {
  toast.value = { visible: true, text: msg }
  clearTimeout(timer)
  timer = setTimeout(() => {
    toast.value.visible = false
  }, 1900)
}

function handleBack() {
  say('返回上一页')
}

function handleCompositionStart() {
  composing.value = true
}

function handleCompositionEnd() {
  composing.value = false
}

function handleConfirm() {
  if (composing.value) {
    return
  }
  const kw = keyword.value.trim()
  if (kw) {
    say(`搜索「${kw}」（原型占位，接口 08 user/therapist/search）`)
  }
}

/* ============ 搜索标签（最近 / 热门） ============ */
function handleChip(word: string) {
  keyword.value = word
  say(`按「${word}」搜索`)
}

/* ============ 猜你想搜结果跳转 ============ */
function handleResult(target: string) {
  const pages: Record<string, string> = {
    'c-service-detail.html': '/pages/service/detail',
    'c-therapist-detail.html': '/pages/therapist/detail',
    'c-merchant-detail.html': '/pages/merchant/detail',
  }
  const url = pages[target]
  if (url) {
    uni.navigateTo({ url })
    return
  }
  say('该入口暂无对应页面')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">搜索</text>

    <header class="page-head">
      <view class="head-row">
        <view class="head-back" aria-label="返回上一页" @tap="handleBack">
          <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
        </view>
        <text class="head-title">搜索</text>
      </view>
    </header>

    <section class="page-body" aria-label="搜索">
      <view class="form-row">
        <text class="form-row__label">搜你想做的服务</text>
        <input
          v-model="keyword"
          class="input"
          type="search"
          placeholder="搜商户、技师或服务，如「肩颈」"
          aria-label="搜索商户、技师或服务"
          @confirm="handleConfirm"
          @compositionstart="handleCompositionStart"
          @compositionend="handleCompositionEnd"
        >
        <text class="form-row__hint">回车即搜索（08 user/therapist/search、user/service/list）</text>
      </view>

      <text class="sec-title">最近搜索</text>
      <view class="chips" aria-label="最近搜索">
        <view class="chip" @tap="handleChip('肩颈舒缓')">肩颈舒缓</view>
        <view class="chip" @tap="handleChip('深度保洁')">深度保洁</view>
        <view class="chip" @tap="handleChip('中式推拿')">中式推拿</view>
        <view class="chip" @tap="handleChip('李师傅')">李师傅</view>
        <view class="chip" @tap="handleChip('汉阳店')">汉阳店</view>
      </view>

      <text class="sec-title">热门搜索</text>
      <view class="chips" aria-label="热门搜索">
        <view class="chip" @tap="handleChip('到家推拿')">到家推拿</view>
        <view class="chip" @tap="handleChip('开荒保洁')">开荒保洁</view>
        <view class="chip" @tap="handleChip('夜间服务')">夜间服务</view>
        <view class="chip" @tap="handleChip('男技师')">男技师</view>
        <view class="chip" @tap="handleChip('头疗')">头疗</view>
      </view>

      <text class="sec-title">猜你想搜</text>
      <view class="list-group" aria-label="推荐结果">
        <view class="list-row" @tap="handleResult('c-service-detail.html')">
          <text class="list-row__label">肩颈舒缓 60 分钟</text>
          <text class="list-row__value num">¥158</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" @tap="handleResult('c-merchant-detail.html')">
          <text class="list-row__label">江城到家 · 汉阳店</text>
          <text class="list-row__value">4.9 · 1.2km</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" @tap="handleResult('c-therapist-detail.html')">
          <text class="list-row__label">李师傅 · 推拿</text>
          <text class="list-row__value">4.9 · 距你 1.8km</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="xs muted">搜索词仅用于匹配商户、技师与服务，不做画像留存；最近搜索可在设置中清除。</text>
    </section>

    <!-- 轻提示 -->
    <view v-if="toast.visible" class="toast is-on">{{ toast.text }}</view>
  </view>
</template>
