<script lang="ts" setup>
/**
 * 心飞到家 · C 端服务项目详情页
 * 1:1 复刻 docs/prototypes/c-service-detail.html
 * 结构：封面图 + 浮层返回顶栏 → 项目信息卡（叠压封面）→ 服务说明 → 三入口行 → 费用试算卡 + 提交订单
 * 数据：无 id 展示原型示例；有 id 拉 08 service/detail，失败显示重试，不冒用默认项目
 * 拆分：服务说明 / 三入口行 / 费用试算条各自成组件（13 §19.2 页面 ≤400 行）。
 */
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { fenToYuan, getServiceDetail } from '@/api/service'
import type { IUserServiceDetail } from '@/api/service'
import { useFootprintReport } from '@/hooks/useFootprintReport'
import { useRealNameGuard } from '@/hooks/useRealNameGuard'
import AppPageHead from '@/components/app-page-head.vue'
import DemoBadge from '@/components/demo-badge.vue'
import ServiceCostBar from './_components/service-cost-bar.vue'
import ServiceDesc from './_components/service-desc.vue'
import ServiceEntrances from './_components/service-entrances.vue'
import type { ServiceEntry } from './_components/types'

defineOptions({ name: 'ServiceDetailPage' })

definePage({
  style: {
    // 自绘浮层页头（page-head--overlay 浮于封面上），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '项目详情',
  },
})

/* ============ 轻提示 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

/* ============ 真实数据（渐进接入） ============ */
// 带 id 进入（来自真实服务列表）→ 拉详情；无 id → 保留原型示例数据
const detail = ref<IUserServiceDetail | null>(null)
const isDemo = ref(false)
const loading = ref(false)
const loadError = ref(false)
const detailId = ref('')

/**
 * 三入口点击触发（原型 c-service-detail.html:250/261/272：跳转技师列表 / 日历时段矩阵 / 地址簿）。
 * M1：技师列表与地址簿已有页面直达；「选择时间」与「提交订单」统一进确认订单页
 * （pages/order/create，平台派单模式——08 §2.5 create 的 therapistId 可选），
 * 时段矩阵在该页内呈现（30 §3.2.2：30min 颗粒度 / 09:00-22:00 / 提前 2h）。
 */
const { ensureRealName } = useRealNameGuard()
/** 浏览足迹：进页布防（来源仅认路由透传且落在 1-4 枚举），离页由 hook 结算上报 */
const { arm } = useFootprintReport()

/** 下单入口收口：未实名先拦截（30 §1.3.1），认证后再进确认订单页 */
async function goCreate() {
  const id = detail.value?.id
  if (!id) {
    say('请先在项目列表选择服务项目')
    return
  }
  if (!(await ensureRealName()))
    return
  uni.navigateTo({ url: `/pages/order/create?serviceId=${id}` })
}

function handleEntry(kind: ServiceEntry['kind']) {
  if (kind === 'therapist') {
    // pages.json：pages/therapist/list 是 tabBar 页（「预约」），只能 switchTab
    uni.switchTab({ url: '/pages/therapist/list' })
    return
  }
  if (kind === 'address') {
    uni.navigateTo({ url: '/pages/address/index' })
    return
  }
  goCreate()
}

function handleTravelFee() {
  say('出行费规则按项目配置，以项目详情为准')
}

function handleSubmit() {
  goCreate()
}

async function loadDetail(id: string) {
  if (loading.value)
    return
  loading.value = true
  loadError.value = false
  try {
    detail.value = await getServiceDetail(id)
  }
  catch (e) {
    console.error('加载服务项目详情失败:', e)
    detail.value = null
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

onLoad((options) => {
  const id = options?.id
  if (!id) {
    isDemo.value = true
    return
  }
  detailId.value = id
  // G4 足迹：项目详情（type=1）；无来源参数时不上报（不发明来源）
  arm(1, id, options?.source)
  void loadDetail(id)
})

const svcName = computed(() => isDemo.value ? '中式全身推拿' : detail.value?.name || '')
const svcPrice = computed(() => isDemo.value ? '218' : detail.value ? fenToYuan(detail.value.price) || '—' : '')
const svcOrigin = computed(() => isDemo.value ? '268' : detail.value?.originalPrice ? fenToYuan(detail.value.originalPrice) : '')
const svcDuration = computed(() => isDemo.value ? '60' : detail.value?.durationMin ? String(detail.value.durationMin) : '—')
const svcTags = computed(() => isDemo.value ? ['保健', '热销中', '爽约包退'] : detail.value?.tags || [])
const svcDesc = computed(() => isDemo.value
  ? '标准化 60 分钟全身推拿服务，由认证技师携带专业工具上门，针对肩颈、腰背等易疲劳部位进行系统调理。'
  : detail.value?.description || '暂无服务说明')
const svcCover = computed(() => detail.value?.images?.[0] || detail.value?.coverImage || (isDemo.value ? '/static/proto/deals/deal-tuina.jpg' : ''))

const descItems = computed(() => isDemo.value
  ? [
      '技师上门携带一次性床单、精油等耗材，全程卫生规范',
      '服务前技师主动确认身体状态与重点部位，按需调整力度',
      '服务结束可在线验收确认，不满意支持申诉退款',
      '适用人群：久坐办公、肩颈僵硬、需全身放松调理者',
    ]
  : [])

const entries: ServiceEntry[] = [
  { kind: 'therapist', icon: '/static/proto/icons/i-16.svg', title: '选择技师（可选）', desc: '可指定技师，不选则由平台就近派单' },
  { kind: 'time', icon: '/static/proto/icons/msg-cat-order-accent.svg', title: '选择时间', desc: '选择上门服务日期与时段' },
  { kind: 'address', icon: '/static/proto/icons/i-map-pin-accent.svg', title: '选择服务地址', desc: '从地址簿选择上门地址' },
]

/** 出行费依赖地址与场景，确认订单页计算；此处不伪造固定金额 */
const costRows = computed(() => [
  { label: '项目费', value: `¥${svcPrice.value}` },
  { label: '出行费', value: '确认订单时计算', action: 'travel' as const },
  { label: '优惠券', value: '确认订单时选择', discount: true },
])
</script>

<template>
  <view class="app" aria-label="心飞到家服务项目详情页">
    <text class="visually-hidden">项目详情</text>

    <!-- 顶栏（浮于封面上） -->
    <AppPageHead mode="bar" :modifier="svcCover ? 'page-head--overlay' : undefined" back-label="返回" />

    <view v-if="loading" class="detail-state" role="status">
      <text>项目详情加载中…</text>
    </view>
    <view v-else-if="loadError" class="detail-state" role="alert">
      <text>项目详情加载失败，请检查网络后重试</text>
      <view class="btn btn--primary btn--sm" hover-class="press-hover" :hover-stay-time="80" @click="loadDetail(detailId)">
        重新加载
      </view>
    </view>
    <view v-else>
      <DemoBadge v-if="isDemo" />

      <!-- 项目封面图 -->
      <view v-if="svcCover" class="cover">
        <image class="cover__img" :src="svcCover" mode="aspectFill" />
      </view>

      <!-- 项目信息卡（叠压封面底部） -->
      <section class="info rise" :class="{ 'info--no-cover': !svcCover }">
        <text class="info__name">{{ svcName }}</text>
        <view class="info__price-row">
          <text class="info__price"><text class="info__price-unit">¥</text>{{ svcPrice }}</text>
          <text v-if="svcOrigin" class="info__origin">¥{{ svcOrigin }}</text>
        </view>
        <view class="info__meta">
          <view class="info__meta-item">
            <image class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
            <text>{{ svcDuration }} 分钟</text>
          </view>
          <view v-if="isDemo" class="info__meta-item">
            <image class="icon" src="/static/proto/icons/kk-card.svg" mode="aspectFit" />
            <text>肩颈重点</text>
          </view>
          <view class="info__meta-item">
            <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
            <text>到家服务</text>
          </view>
        </view>
        <view class="info__tags">
          <text
            v-for="(tag, i) in svcTags"
            :key="tag"
            class="tag"
            :class="{ 'tag--brand': i === 0, 'tag--ok': i === 2 }"
          >
            {{ tag }}
          </text>
        </view>
      </section>

      <!-- 服务说明 -->
      <ServiceDesc class="rise rise--d1" :desc="svcDesc" :items="descItems" />

      <!-- 三入口行：选技师 / 选时间 / 选地址 -->
      <ServiceEntrances class="rise rise--d2" :entries="entries" @pick="handleEntry" />

      <!-- 费用试算卡 + 提交订单 -->
      <ServiceCostBar
        class="rise rise--d3"
        :rows="costRows"
        :total="`¥${svcPrice}`"
        hint="项目价，出行费以确认订单为准"
        @travel="handleTravelFee"
        @submit="handleSubmit"
      />
    </view>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-service-detail.html <style>（页面私有：封面 + 信息卡）
 * 颜色/间距/圆角走令牌；封面高 220、叠压 -40 等固定尺寸按原型字面值。
 * 入场动效与按压反馈分别走共享层 `.rise` 与 hover-class="press-hover"。 */

/* ============ 项目封面图 ============ */
.cover {
  position: relative;
  width: 100%;
  height: 220px;
  overflow: hidden;
  background: var(--color-hero-bg);
}

.cover__img {
  display: block;
  width: 100%;
  height: 100%;
}

/* ============ 项目信息卡 ============ */
.detail-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-3xl) var(--page-gutter);
  color: var(--color-muted);
  font-size: var(--text-sm);
  text-align: center;
}

.info.info--no-cover {
  margin-top: var(--space-sm);
}

.info {
  position: relative;
  z-index: 1;
  margin: -40px var(--page-gutter) 0;
  padding: var(--space-lg) var(--space-md) var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

/* 原型是 h1：块级 + app.css:7 的 --leading-tight / --tracking-display */
.info__name {
  display: block;
  font-size: var(--text-xl);
  font-weight: 800;
  line-height: var(--leading-tight);
  letter-spacing: var(--tracking-display);
  color: var(--color-ink-deep);
}

.info__price-row {
  display: flex;
  align-items: baseline;
  gap: var(--space-xs);
  margin-top: var(--space-xs);
}

.info__price {
  font-family: var(--font-num);
  font-size: var(--text-2xl);
  font-weight: 800;
  line-height: 1;
  color: var(--color-alert-cta);
}

.info__price-unit {
  font-size: var(--text-sm);
  font-weight: 600;
}

.info__origin {
  font-size: var(--text-sm);
  color: var(--color-muted);
  text-decoration: line-through;
}

.info__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.info__meta-item {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.info__meta-item .icon {
  width: 15px;
  height: 15px;
  color: var(--color-accent-deep);
}

.info__tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
}
</style>
