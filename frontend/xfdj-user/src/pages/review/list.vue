<script lang="ts" setup>
import { allowGuest } from '@/utils/guest'
import type { IReviewListItem } from '@/api/review'
import { getMyReviews, replyReview } from '@/api/review'
import { errorMessage } from '@/utils/error'
import { computed, onMounted, ref } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { useTokenStore } from '@/stores/token'
import DemoBadge from '@/components/demo-badge.vue'
import EmptyState from '@/components/empty-state.vue'
import SkeletonList from '@/components/skeleton-list.vue'

defineOptions({ name: 'ReviewList' })

/**
 * 原型示例评价 —— 逐条对应 docs/prototypes/c-my-reviews.html。
 * 仅用于「未登录 / 接口不可用」时的首屏兜底；已登录且接口正常时走真实数据。
 *
 * 字段缺口（不得自造接口，已登记 45 §8）：
 *   08 §2.8 评价 list 响应只有评价自身字段（reviewId/orderId/therapistId/...），
 *   没有商户名 / 服务名 / 时长，所以原型卡里的「江城到家 · 汉阳店」「肩颈舒缓 60 分钟」
 *   在真实数据下要降级。
 */
interface IDemoReview {
  reviewId: string
  merchantName: string
  serviceName: string
  /** 原型服务行时长文案（第 3 条为「3 小时」而非分钟数，故用文本而非数值） */
  durationText: string
  therapistName: string
  overallRating: number
  content: string
  createdAt: string
  /**
   * 原型仅「康悦到家」那条显示追加按钮（未追评过）；已追加的 reply 非空则不显示。
   * M1 口径：该列为**用户自己的补充说明**（30 §8.4；后端 ReviewReplyReq 复用同列，
   * M2 拆独立 follow_up 列），故 demo 文案按“未追评/已追评”二态示意。
   */
  reply: string | null
  /** 评价是否匿名（IReviewListItem 含此字段，demo 评价默认非匿名，缺省即 falsy） */
  isAnonymous?: boolean
}

const DEMO_REVIEWS: IDemoReview[] = [
  { reviewId: 'RV202611120001', merchantName: '江城到家 · 汉阳店', serviceName: '肩颈舒缓', durationText: '60 分钟', therapistName: '李师傅', overallRating: 4.9, content: '技师准时到家，手法很专业，肩颈松快很多；工具带得很齐，服务前后都有消毒。', createdAt: '2026-11-12 20:40:00', reply: '谢谢认可，会继续保持。' },
  { reviewId: 'RV202611080002', merchantName: '康悦到家 · 江汉店', serviceName: '中式推拿', durationText: '90 分钟', therapistName: '张师傅', overallRating: 4.6, content: '整体满意，沟通响应快；上门比预约时间晚了 10 分钟，技师提前电话说明了。', createdAt: '2026-11-08 19:15:00', reply: null },
  { reviewId: 'RV202610260003', merchantName: '安馨家政 · 武昌店', serviceName: '深度保洁', durationText: '3 小时', therapistName: '王阿姨', overallRating: 5.0, content: '阿姨特别细致，厨房和卫生间都擦到发亮，走的时候还把垃圾带下楼了。', createdAt: '2026-10-26 09:00:00', reply: '多谢肯定。' },
]

/** 原型汇总卡为「已发布 12 条」，示例只列 3 条明细，汇总数按原型口径展示 */
const DEMO_TOTAL = 12

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '我的评价',
    enablePullDownRefresh: true,
  },
})

const tokenStore = useTokenStore()

const loading = ref(false)
const reviews = ref<IReviewListItem[]>([])
/** true = 当前渲染的是原型示例数据（未登录，或已登录但接口失败） */
const isDemo = ref(false)

type ReviewItem = IReviewListItem | IDemoReview

function useDemo(reason: string) {
  reviews.value = DEMO_REVIEWS as unknown as IReviewListItem[]
  isDemo.value = true
  console.warn('评价列表回落原型示例数据：', reason)
}

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

async function loadData() {
  if (!tokenStore.hasLogin && !allowGuest()) {
    useDemo('未登录')
    return
  }
  if (loading.value)
    return
  loading.value = true
  try {
    reviews.value = await getMyReviews({ hideErrorToast: true })
    isDemo.value = false
    if (!reviews.value.length)
      useDemo('接口返回空列表')
  }
  catch (err) {
    console.error('加载评价列表失败', err)
    useDemo('接口不可用')
    say('评价列表加载失败，已显示示例评价')
  }
  finally {
    loading.value = false
  }
}

onMounted(loadData)
onShow(loadData)
onPullDownRefresh(async () => {
  await loadData()
  uni.stopPullDownRefresh()
})

// ============ 展示派生 ============
/** 按评价月份分组（原型 sec-title「2026-11」），按月份倒序 */
const groups = computed(() => {
  const map = new Map<string, ReviewItem[]>()
  for (const item of (reviews.value as unknown as ReviewItem[])) {
    const key = (item.createdAt || '').slice(0, 7) || '未知'
    const list = map.get(key)
    if (list)
      list.push(item)
    else
      map.set(key, [item])
  }
  return Array.from(map.entries())
    .sort((a, b) => b[0].localeCompare(a[0]))
    .map(([key, items]) => ({ key, items }))
})

/**
 * 平均分（原型汇总卡 tag--brand「4.8 分」）。
 * 示例 3 条均值为 (4.9+4.6+5.0)/3 = 4.83 → 4.8，与原型一致，无需特例。
 */
const avgText = computed(() => {
  if (!reviews.value.length)
    return '0.0'
  const sum = reviews.value.reduce((s, r) => s + (r.overallRating || 0), 0)
  return (sum / reviews.value.length).toFixed(1)
})

/** 汇总条数：示例模式下按原型汇总口径 12 条 */
const totalText = computed(() => (isDemo.value ? DEMO_TOTAL : reviews.value.length))

/** 评分标签：原型为一位小数（4.9 / 5.0） */
function ratingText(rating: number) {
  return (rating || 0).toFixed(1)
}

/** 标题行：优先商户名（原型口径），真实接口无此字段时降级为技师名/匿名 */
function titleOf(item: ReviewItem) {
  const demo = item as Partial<IDemoReview>
  if (demo.merchantName)
    return demo.merchantName
  return item.isAnonymous ? '匿名用户' : (item.therapistName || '匿名用户')
}

/**
 * 服务信息：原型为「肩颈舒缓 60 分钟」。
 * 真实接口无服务名/时长（45 §8 缺口），降级展示「服务已完成」。
 */
function serviceLabel(item: ReviewItem) {
  const demo = item as Partial<IDemoReview>
  if (demo.serviceName && demo.durationText)
    return `${demo.serviceName} ${demo.durationText}`
  return '服务已完成'
}

/** 时间：2026-11-12T20:40:00 → 11-12 20:40（原型口径） */
function mdTime(s?: string) {
  if (!s)
    return ''
  const m = s.match(/(\d{4})-(\d{2})-(\d{2})[T ](\d{2}):(\d{2})/)
  return m ? `${m[2]}-${m[3]} ${m[4]}:${m[5]}` : s
}

function goSubmit() {
  uni.navigateTo({ url: '/pages/review/submit' })
}

/**
 * 补充说明（30 §8.4：本人评价 · 提交后 72h 内可追加 1 次 · ≤200 字）。
 * 口径：与后端 ReviewServiceImpl.reply 的归属 / 重复 / 72h 窗口校验一致；
 * 演示数据不给假成功（同 address 页），登录后走真实接口。
 */
const replying = ref(false)

function handleReply(item: ReviewItem) {
  if (isDemo.value) {
    say('当前为演示数据，登录后操作')
    return
  }
  if (replying.value)
    return
  uni.showModal({
    title: '补充说明',
    editable: true,
    placeholderText: '请输入补充说明（200 字以内）',
    confirmText: '提交',
    success: async (res) => {
      if (!res.confirm)
        return
      const content = (res.content || '').trim()
      if (!content) {
        say('补充说明不能为空')
        return
      }
      if (content.length > 200) {
        say('补充说明不能超过 200 字')
        return
      }
      replying.value = true
      try {
        await replyReview(item.reviewId, { content })
        say('补充说明已提交')
        await loadData()
      }
      catch (e) {
        console.error('提交补充说明失败:', e)
        say(errorMessage(e, '提交失败，请稍后重试'))
      }
      finally {
        replying.value = false
      }
    },
  })
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">我的评价</text>
    <app-page-head title="我的评价">
      <template #right>
        <view class="head-action" @tap="goSubmit" hover-class="press-hover" :hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />评价
        </view>
      </template>
    </app-page-head>

    <!-- 示例数据模式下未登录也渲染（原型首屏即为示例评价） -->
    <view v-if="(tokenStore.hasLogin || isDemo) && groups.length" class="page-body" aria-label="我的评价">
      <!-- 汇总卡 -->
      <view class="card row row--sm">
        <DemoBadge v-if="isDemo" />
        <text class="small muted">已发布</text>
        <text class="strong">{{ totalText }} 条</text>
        <text class="spacer" />
        <text class="small muted">平均</text>
        <text class="tag tag--brand">{{ avgText }} 分</text>
      </view>

      <!-- 按月份分组的评价卡 -->
      <template v-for="group in groups" :key="group.key">
        <text class="sec-title">{{ group.key }}</text>
        <view v-for="item in group.items" :key="item.reviewId" class="card stack stack--xs">
          <view class="row row--sm">
            <text class="strong">{{ titleOf(item) }}</text>
            <text class="tag tag--brand">{{ ratingText(item.overallRating) }}</text>
          </view>
          <text class="small">{{ item.content || '用户未填写评价内容' }}</text>
          <!-- 我的补充说明（30 §8.4.2：附挂在原评价下方）；演示态 reply 为示意文案，不渲染 -->
          <text v-if="!isDemo && item.reply" class="xs muted">我的补充说明：{{ item.reply }}</text>
          <view class="rule" />
          <view class="row row--sm">
            <text class="xs muted">{{ serviceLabel(item) }}</text>
            <text class="xs muted">技师 {{ item.isAnonymous ? '匿名' : (item.therapistName || '—') }}</text>
            <text class="spacer" />
            <text class="xs muted num">{{ mdTime(item.createdAt) }}</text>
          </view>
          <view v-if="!item.reply" class="btn btn--sm btn--quiet" @tap="handleReply(item)" hover-class="press-hover" :hover-stay-time="80">
            追加评价
          </view>
        </view>
      </template>

      <text class="xs muted">评价发布后不可删除，可在提交后 72 小时内追加一次补充说明（30 §8.4）；含真人信息的内容需过反作弊审核。</text>
    </view>

    <!-- 加载骨架屏（首屏异步占位，54 报告阶段二 #6） -->
    <SkeletonList v-else-if="loading" :rows="3" :cover="false" />

    <!-- 空态 -->
    <EmptyState
      v-else-if="tokenStore.hasLogin && !isDemo"
      icon="no-result"
      text="暂无评价"
      subtext="完成服务后可以评价哦"
    />

    <!-- 未登录（示例数据模式下不重复提示登录；加载中由骨架屏占位） -->
    <EmptyState v-if="!loading && !tokenStore.hasLogin && !isDemo" icon="lock" text="请先登录">
      <template #action>
        <navigator url="/pages/login/index" class="empty-state__btn">
          去登录
        </navigator>
      </template>
    </EmptyState>

    <app-toast ref="toastRef" />
  </view>
</template>

<!-- 样式统一：共享类（page-head 及 head 前缀类、card、row、row--sm、spacer、stack、stack--xs、
 * rule、sec-title、tag--brand、small、strong、xs、muted、num、btn--sm、btn--quiet）
 * 全部由全局 style/ 提供，本页无页面私有样式。 -->

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：评价列表加载即一次轻升（仅一次）。
 * 点按反馈：顶栏操作、追加评价按钮按下微缩，过渡走令牌。 */
@keyframes rl-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > .stack {
  animation: rl-rise var(--dur-long) var(--ease-out) both;
}

.head-action,
.btn,
.list-row {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.97);
  }
}

.list-row:active {
  background-color: var(--color-paper-2);
}
</style>
