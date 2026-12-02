<script lang="ts" setup>
/**
 * 心飞到家 · C 端搜索页
 * 1:1 复刻 docs/prototypes/c-search.html
 * 结构：返回顶栏「搜索」→ 搜索框 → 最近搜索 / 热门搜索标签组 → 搜索结果列表
 * 数据：08 §2.3 GET /api/v1/user/therapist/search（2026-11-21 接线）
 *
 * 口径说明：service/list 无 keyword 入参（08 §2.2），故搜索仅覆盖技师；
 * 原型「猜你想搜」3 条静态推荐无接口来源，按 56 §5-Q3 甲展示原型示例 + 「演示数据」角标（不发明接口）。
 */
import { onUnload } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { fenToYuan } from '@/api/service'
import { formatDistance, levelLabel, searchTherapists } from '@/api/therapist'
import type { ITherapistListItem } from '@/api/therapist'
import DemoBadge from '@/components/demo-badge.vue'

defineOptions({ name: 'SearchIndexPage' })

definePage({
  style: {
    // 自绘页头（page-head），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '搜索',
  },
})

const FALLBACK_AVATAR = '/static/proto/avatars/tech-senior.jpg'

/** 原型示例推荐（c-search.html「猜你想搜」）；无接口来源，仅作静态示例展示 */
const DEMO_SUGGESTIONS = [
  { label: '肩颈舒缓 60 分钟', value: '¥158', kw: '肩颈舒缓' },
  { label: '江城到家 · 汉阳店', value: '4.9 · 1.2km', kw: '汉阳店' },
  { label: '李师傅 · 推拿', value: '4.9 · 距你 1.8km', kw: '李师傅' },
]

/* ============ 搜索词与中文输入组合态 ============ */
const keyword = ref('')
// 中文输入法候选确认也会触发 Enter，需跳过，避免误提交空搜索
const composing = ref(false)

/* ============ 搜索结果（08 §2.3） ============ */
const results = ref<ITherapistListItem[]>([])
const searched = ref(false)
const searching = ref(false)
const searchError = ref(false)
let searchSequence = 0

/* ============ 轻提示 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  uni.navigateBack()
}

function handleCompositionStart() {
  composing.value = true
}

function handleCompositionEnd() {
  composing.value = false
}

async function doSearch(word?: string) {
  const kw = (word ?? keyword.value).trim()
  const requestId = ++searchSequence
  if (!kw) {
    results.value = []
    searched.value = false
    searching.value = false
    searchError.value = false
    say('请输入搜索词')
    return
  }
  keyword.value = kw
  results.value = []
  searched.value = true
  searching.value = true
  searchError.value = false
  try {
    const res = await searchTherapists(kw)
    if (requestId !== searchSequence)
      return
    results.value = res?.list ?? []
  }
  catch (e) {
    if (requestId !== searchSequence)
      return
    console.error('搜索技师失败:', e)
    results.value = []
    searchError.value = true
  }
  finally {
    if (requestId === searchSequence)
      searching.value = false
  }
}

onUnload(() => {
  searchSequence++
})

function handleConfirm() {
  if (composing.value) {
    return
  }
  doSearch()
}

/* ============ 搜索标签（最近 / 热门） ============ */
function handleChip(word: string) {
  keyword.value = word
  doSearch(word)
}

/* ============ 猜你想搜（原型示例，点击用关键词搜索） ============ */
function handleSuggestion(item: { kw: string }) {
  handleChip(item.kw)
}

/* ============ 结果跳转 ============ */
function handleResultItem(item: ITherapistListItem) {
  // source=1 搜索（搜索结果进入，G4 足迹来源）
  uni.navigateTo({ url: `/pages/therapist/detail?id=${encodeURIComponent(item.id)}&source=1` })
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">搜索</text>

    <app-page-head title="搜索" @back="handleBack" />

    <section class="page-body" aria-label="搜索">
      <view class="form-row">
        <text class="form-row__label">搜你想做的服务</text>
        <input
          v-model="keyword"
          class="input"
          type="text"
          role="searchbox"
          placeholder="搜索技师姓名或专长，如「肩颈舒缓」"
          aria-label="搜索技师姓名或专长"
          @confirm="handleConfirm"
          @compositionstart="handleCompositionStart"
          @compositionend="handleCompositionEnd"
        >
        <text class="form-row__hint">回车即搜索</text>
      </view>

      <text class="sec-title">最近搜索</text>
      <view class="chips" aria-label="最近搜索">
        <view class="chip" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleChip('肩颈舒缓')" @keydown.enter="handleChip('肩颈舒缓')" @keydown.space.prevent @keyup.space="handleChip('肩颈舒缓')">
          肩颈舒缓
        </view>
        <view class="chip" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleChip('深度保洁')" @keydown.enter="handleChip('深度保洁')" @keydown.space.prevent @keyup.space="handleChip('深度保洁')">
          深度保洁
        </view>
        <view class="chip" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleChip('中式推拿')" @keydown.enter="handleChip('中式推拿')" @keydown.space.prevent @keyup.space="handleChip('中式推拿')">
          中式推拿
        </view>
        <view class="chip" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleChip('李师傅')" @keydown.enter="handleChip('李师傅')" @keydown.space.prevent @keyup.space="handleChip('李师傅')">
          李师傅
        </view>
        <view class="chip" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleChip('汉阳店')" @keydown.enter="handleChip('汉阳店')" @keydown.space.prevent @keyup.space="handleChip('汉阳店')">
          汉阳店
        </view>
      </view>

      <text class="sec-title">热门搜索</text>
      <view class="chips" aria-label="热门搜索">
        <view class="chip" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleChip('到家推拿')" @keydown.enter="handleChip('到家推拿')" @keydown.space.prevent @keyup.space="handleChip('到家推拿')">
          到家推拿
        </view>
        <view class="chip" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleChip('开荒保洁')" @keydown.enter="handleChip('开荒保洁')" @keydown.space.prevent @keyup.space="handleChip('开荒保洁')">
          开荒保洁
        </view>
        <view class="chip" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleChip('夜间服务')" @keydown.enter="handleChip('夜间服务')" @keydown.space.prevent @keyup.space="handleChip('夜间服务')">
          夜间服务
        </view>
        <view class="chip" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleChip('男技师')" @keydown.enter="handleChip('男技师')" @keydown.space.prevent @keyup.space="handleChip('男技师')">
          男技师
        </view>
        <view class="chip" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleChip('头疗')" @keydown.enter="handleChip('头疗')" @keydown.space.prevent @keyup.space="handleChip('头疗')">
          头疗
        </view>
      </view>

      <view v-if="!searched" class="sec-head">
        <text class="sec-title">猜你想搜</text>
        <DemoBadge />
      </view>
      <view v-if="!searched" class="list-group" aria-label="猜你想搜">
        <view
          v-for="item in DEMO_SUGGESTIONS"
          :key="item.label"
          class="list-row"
          role="button"
          tabindex="0"
          hover-class="press-hover"
          :hover-stay-time="80"
          @tap="handleSuggestion(item)"
          @keydown.enter="handleSuggestion(item)"
          @keydown.space.prevent @keyup.space="handleSuggestion(item)"
        >
          <text class="list-row__label">{{ item.label }}</text>
          <text class="list-row__value num">{{ item.value }}</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <template v-if="searched">
        <text class="sec-title">搜索结果</text>
        <view class="list-group" aria-label="搜索结果">
          <view v-if="searching" class="stack stack--sm" role="status">
            <text class="sm muted">搜索中…</text>
          </view>
          <view v-else-if="searchError" class="stack stack--sm" role="alert">
            <text class="sm muted">搜索失败，请重试</text>
            <view class="btn btn--sm btn--quiet" role="button" tabindex="0" @tap="doSearch(keyword)" @keydown.enter="doSearch(keyword)" @keydown.space.prevent @keyup.space="doSearch(keyword)">
              <text>重试</text>
            </view>
          </view>
          <template v-else>
            <view v-for="item in results" :key="item.id" class="t-result" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleResultItem(item)" @keydown.enter="handleResultItem(item)" @keydown.space.prevent @keyup.space="handleResultItem(item)">
              <view class="t-result__avatar">
                <image class="t-result__img" :src="item.avatar || FALLBACK_AVATAR" mode="aspectFill" />
              </view>
              <view class="t-result__body">
                <view class="t-result__top">
                  <text class="t-result__name">{{ item.name }}</text>
                  <text v-if="levelLabel(item.level)" class="t-result__level">{{ levelLabel(item.level) }}</text>
                  <text class="t-result__rating"><wd-icon name="star-fill" class="t-result__star" size="12" /> {{ Number(item.rating).toFixed(1) }}</text>
                </view>
                <view class="t-result__meta">
                  <text>{{ formatDistance(item.distance) }}</text>
                  <text v-if="item.services.length"> · {{ item.services[0].name }} ¥{{ fenToYuan(item.services[0].price) }} 起</text>
                </view>
              </view>
              <image class="t-result__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
            </view>
            <text v-if="!results.length" class="xs muted">未找到相关技师，换个关键词试试</text>
          </template>
        </view>
      </template>

      <text class="xs muted">搜索词仅用于匹配技师姓名与专长标签，不做画像留存。</text>
    </section>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：搜索内容加载即一次轻升（仅一次）。
 * 点按反馈：搜索标签、推荐结果行按下微缩，过渡走令牌。 */
@keyframes sq-rise {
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
  animation: sq-rise var(--dur-long) var(--ease-out) both;
}

/* 分组标题 + 演示角标 */
.sec-head {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
}

/* 搜索结果行（08 §2.3 TherapistListItemResp） */
.t-result {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-sm);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
}

.t-result__avatar {
  flex: none;
  width: var(--geo-avatar-lg);
  height: var(--geo-avatar-lg);
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.t-result__img {
  display: block;
  width: 100%;
  height: 100%;
}

.t-result__body {
  flex: 1;
  min-width: 0;
}

.t-result__top {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}

.t-result__name {
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.t-result__level {
  padding: 1px var(--space-tight);
  font-size: var(--text-2xs);
  font-weight: 600;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-2xs);
}

.t-result__rating {
  display: inline-flex;
  align-items: center;
  gap: var(--space-3xs);
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-alert-strong);
}

.t-result__star {
  flex: none;
  color: var(--color-alert-strong);
}

.t-result__meta {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.t-result__chevron {
  flex: none;
}

.t-result:focus-visible {
  outline: 2px solid var(--color-focus);
  outline-offset: 2px;
}

.chip,
.list-row,
.t-result {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}

.list-row:active {
  transform: scale(0.99);
  background-color: var(--color-paper-2);
}
</style>
