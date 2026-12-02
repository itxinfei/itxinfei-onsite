<script lang="ts" setup>
import { onLoad, onReachBottom } from '@dcloudio/uni-app'
import { ref } from 'vue'
import type { IFootprint } from '@/api/footprint'
import { deleteFootprint, getFootprintList } from '@/api/footprint'
import { getServiceDetail } from '@/api/service'
import { getTherapistDetail } from '@/api/therapist'
import DemoBadge from '@/components/demo-badge.vue'
import EmptyState from '@/components/empty-state.vue'
import SkeletonList from '@/components/skeleton-list.vue'
import { useTokenStore } from '@/stores/token'
import { allowGuest } from '@/utils/guest'
import { FOOTPRINT_SOURCE_LABEL } from '@/utils/footprint'

defineOptions({ name: 'FootprintPage' })

definePage({
  style: {
    navigationBarTitleText: '我的足迹',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端我的足迹
 * 1:1 复刻 docs/prototypes/c-footprint.html（结构 / 文案 / 素材）
 * 样式来源：c-footprint.html <style>（仅 body 底色）+ app.css 共享类
 * 图标：#i-trash 无同名文件 → msg-clear-ink2.svg（垃圾桶同义）
 *
 * 数据：接 08 §2.9 `GET /api/v1/user/footprint/list`（分页 · 近 30 天）。
 * 列表只返回 type + targetId，浏览对象名称按类型取对应域（技师 / 服务详情）；
 * 清空 = 逐条 `DELETE /api/v1/user/footprint/{id}`（08 无批量清空接口，不发明）。
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

const tokenStore = useTokenStore()

const PAGE_SIZE = 10

interface FootRow {
  /** 真实足迹 ID；演示行为空 */
  fpId?: string
  type?: 1 | 2
  targetId?: string
  label: string
  time: string
  /** 演示态跳转目标（原型 html → 路由） */
  fallbackPage?: string
  /** 来源标识（30 §10：搜索/运营位/分享/复购） */
  source?: string
}

interface FootGroup {
  day: string
  rows: FootRow[]
}

/** 未登录 / 接口不可用时的原型示例数据（与技师列表同口径） */
const DEMO_GROUPS: FootGroup[] = [
  {
    day: '今天',
    rows: [
      { label: '江城到家 · 汉阳店', time: '14:26', fallbackPage: 'c-merchant-detail.html' },
      { label: '康悦到家 · 江汉店', time: '11:08', fallbackPage: 'c-merchant-detail.html' },
      { label: '技师 李师傅 · 推拿', time: '09:41', fallbackPage: 'c-therapist-detail.html' },
    ],
  },
  {
    day: '11-16',
    rows: [
      { label: '安馨家政 · 武昌店', time: '20:15', fallbackPage: 'c-merchant-detail.html' },
      { label: '肩颈舒缓 60 分钟', time: '20:12', fallbackPage: 'c-service-detail.html' },
    ],
  },
]

const groups = ref<FootGroup[]>([])
const loading = ref(false)
const finished = ref(false)
const pageNum = ref(1)
/** true = 当前渲染的是原型示例数据 */
const isDemo = ref(false)
const clearing = ref(false)
const loadError = ref(false)

function pad2(n: number) {
  return n < 10 ? `0${n}` : `${n}`
}

/** 足迹时间 → 分组日期标签（今天 / 昨天 / MM-DD）与 HH:mm */
function splitViewedAt(viewedAt: string) {
  const raw = String(viewedAt || '').replace('T', ' ')
  const datePart = raw.slice(0, 10)
  const timePart = raw.slice(11, 16)
  const now = new Date()
  const todayStr = `${now.getFullYear()}-${pad2(now.getMonth() + 1)}-${pad2(now.getDate())}`
  const yest = new Date(now.getTime() - 86400000)
  const yestStr = `${yest.getFullYear()}-${pad2(yest.getMonth() + 1)}-${pad2(yest.getDate())}`
  let day = datePart.slice(5)
  if (datePart === todayStr)
    day = '今天'
  else if (datePart === yestStr)
    day = '昨天'
  return { day, time: timePart || '--:--' }
}

/** 取浏览对象名称：type 1=项目 / 2=技师（失败退回 ID 占位，不阻断列表） */
async function resolveLabel(type: number, targetId: string) {
  try {
    if (type === 2) {
      const d = await getTherapistDetail(targetId)
      return d?.name ? `技师 ${d.name}` : `技师 #${targetId}`
    }
    if (type === 1) {
      const d = await getServiceDetail(targetId)
      return d?.name || `服务 #${targetId}`
    }
  }
  catch {
    // 对象已下架 / 详情不可取：保留 ID 占位
  }
  return type === 2 ? `技师 #${targetId}` : `服务 #${targetId}`
}

async function buildGroups(items: IFootprint[]) {
  const entries = await Promise.all(
    items.map(async (fp) => {
      const { day, time } = splitViewedAt(fp.viewedAt)
      const row: FootRow = {
        fpId: fp.id,
        type: fp.type,
        targetId: fp.targetId,
        label: await resolveLabel(fp.type, fp.targetId),
        time,
        source: FOOTPRINT_SOURCE_LABEL[fp.source || 0] || '',
      }
      return { day, row }
    }),
  )
  // 后端按 viewedAt 降序返回，同日期相邻：顺序遍历即可就地分组
  const map: FootGroup[] = []
  for (const { day, row } of entries) {
    const last = map[map.length - 1]
    if (last && last.day === day)
      last.rows.push(row)
    else map.push({ day, rows: [row] })
  }
  return map
}

async function loadFootprints(reset = false) {
  if (loading.value || isDemo.value)
    return
  if (!tokenStore.hasLogin && !allowGuest()) {
    isDemo.value = true
    groups.value = DEMO_GROUPS
    finished.value = true
    return
  }
  loading.value = true
  loadError.value = false
  if (reset) {
    pageNum.value = 1
    finished.value = false
    groups.value = []
  }
  try {
    const res = await getFootprintList({ pageNum: pageNum.value, pageSize: PAGE_SIZE }, { hideErrorToast: true })
    const items = res?.list ?? []
    const next = await buildGroups(items)
    if (reset) {
      groups.value = next
    }
    else if (next.length) {
      const last = groups.value[groups.value.length - 1]
      if (last && next[0].day === last.day)
        last.rows.push(...next[0].rows)
      if (next.length > 1)
        groups.value.push(...next.slice(1))
    }
    finished.value = (pageNum.value * PAGE_SIZE) >= (res?.total ?? 0)
    if (!finished.value)
      pageNum.value += 1
    isDemo.value = false
    if (!items.length && reset)
      finished.value = true
  }
  catch (e) {
    console.error('加载足迹失败：', e)
    loadError.value = true
    say('足迹加载失败，请重试')
  }
  finally {
    loading.value = false
  }
}

onLoad(() => loadFootprints(true))

onReachBottom(() => {
  if (!loading.value && !finished.value && !isDemo.value && !loadError.value)
    loadFootprints()
})

/* ============ 交互 ============ */

const PAGE_MAP: Record<string, string> = {
  'c-therapist-detail.html': '/pages/therapist/detail',
  'c-merchant-detail.html': '/pages/merchant/detail',
  'c-service-detail.html': '/pages/service/detail',
}

function goRow(row: FootRow) {
  if (row.fpId && row.targetId) {
    if (row.type === 2) {
      // source=4 复购（足迹回访进入，G4 足迹来源）
      uni.navigateTo({ url: `/pages/therapist/detail?id=${row.targetId}&source=4` })
      return
    }
    if (row.type === 1) {
      uni.navigateTo({ url: `/pages/service/detail?id=${row.targetId}&source=4` })
      return
    }
  }
  const url = row.fallbackPage ? PAGE_MAP[row.fallbackPage] : undefined
  if (url) {
    uni.navigateTo({ url })
    return
  }
  say('页面开发中')
}

/** 清空全部足迹：08 只有单条删除，先取全部分页再逐条 DELETE */
async function clearAll() {
  if (clearing.value || loadError.value || isDemo.value)
    return
  clearing.value = true
  try {
    const ids = new Set<string>()
    let pageNum = 1
    let total = 0
    do {
      const res = await getFootprintList({ pageNum, pageSize: PAGE_SIZE }, { hideErrorToast: true })
      const items = res?.list ?? []
      total = res?.total ?? 0
      items.forEach(item => ids.add(item.id))
      pageNum += 1
      if (!items.length)
        break
    } while (ids.size < total)
    await Promise.all([...ids].map(id => deleteFootprint(id)))
    say(`已清空 ${ids.size} 条足迹`)
    await loadFootprints(true)
  }
  catch (e) {
    console.error('清空足迹失败：', e)
    say('清空失败，请稍后重试')
  }
  finally {
    clearing.value = false
  }
}

function handleClear() {
  uni.showModal({
    title: '清空足迹',
    content: '将删除全部浏览足迹，不可恢复',
    confirmText: '清空',
    success: (res) => {
      if (res.confirm)
        clearAll()
    },
  })
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">我的足迹</text>
    <app-page-head title="我的足迹">
      <template #right>
        <view class="head-action" hover-class="press-hover" :hover-stay-time="80" @tap="handleClear">
          <image class="icon" src="/static/proto/icons/msg-clear-ink2.svg" mode="aspectFit" />
          <text>清空</text>
        </view>
      </template>
    </app-page-head>

    <!-- 示例数据角标：未登录 / 接口不可用时展示原型示例数据 -->
    <view v-if="isDemo" class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">当前展示原型示例足迹，登录后记录真实浏览</text>
    </view>

    <view class="page-body" aria-label="浏览足迹">
      <view v-if="loadError" class="card stack stack--sm" role="alert">
        <text class="sm">足迹加载失败，请重试</text>
        <view class="btn btn--sm btn--quiet" role="button" tabindex="0" @tap="loadFootprints(true)" @keydown.enter="loadFootprints(true)" @keyup.space="loadFootprints(true)">
          <text>{{ loading ? '加载中…' : '重试' }}</text>
        </view>
      </view>
      <SkeletonList v-else-if="loading && !groups.length" :rows="3" :cover="false" />
      <EmptyState
        v-else-if="!groups.length"
        icon="no-result"
        compact
        text="还没有浏览足迹"
        subtext="看过的技师和服务会记在这里，保留 30 天"
      />
      <template v-else>
        <view v-for="g in groups" :key="g.day">
          <text class="sec-title">{{ g.day }}</text>
          <view class="list-group" :aria-label="`${g.day} 的足迹`">
            <view
              v-for="row in g.rows"
              :key="row.fpId || row.label"
              class="list-row"
              hover-class="press-hover"
              :hover-stay-time="80"
              @tap="goRow(row)"
            >
              <text class="list-row__label">{{ row.label }}</text>
              <text v-if="row.source" class="list-row__source">{{ row.source }}</text>
              <text class="list-row__value num">{{ row.time }}</text>
              <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
            </view>
          </view>
        </view>
      </template>

      <text class="xs muted">足迹仅本人可见，保留 30 天；关闭记录后不再产生新足迹。</text>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 点按反馈：列表行按下微缩 + 底色过渡，过渡走令牌，不裸写色值。
 * 入场：内容区加载即一次轻升（仅一次，不做滚动入场）。 */
@keyframes pf-rise {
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
  animation: pf-rise var(--dur-long) var(--ease-out) both;
}

.list-row__source {
  flex: none;
  padding: 0 var(--space-2xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
  background: var(--color-paper-3);
  border-radius: var(--radius-2xs);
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
