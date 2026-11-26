<script lang="ts" setup>
import { ref } from 'vue'
import DemoBadge from '@/components/demo-badge.vue'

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
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

interface FootprintRow {
  label: string
  time: string
  page: string
}

const today: FootprintRow[] = [
  { label: '江城到家 · 汉阳店', time: '14:26', page: 'c-merchant-detail.html' },
  { label: '康悦到家 · 江汉店', time: '11:08', page: 'c-merchant-detail.html' },
  { label: '技师 李师傅 · 推拿', time: '09:41', page: 'c-therapist-detail.html' },
]

const day1116: FootprintRow[] = [
  { label: '安馨家政 · 武昌店', time: '20:15', page: 'c-merchant-detail.html' },
  { label: '肩颈舒缓 60 分钟', time: '20:12', page: 'c-service-detail.html' },
]

// data-page 目标页 → 已存在 src/pages/ 的路由；其余按原型占位提示
const PAGE_MAP: Record<string, string> = {
  'c-therapist-detail.html': '/pages/therapist/detail',
  'c-merchant-detail.html': '/pages/merchant/detail',
  'c-service-detail.html': '/pages/service/detail',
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
    <text class="visually-hidden">我的足迹</text>
    <app-page-head title="我的足迹">
      <template #right>
        <view class="head-action" @tap="say('清空全部足迹（需二次确认）')" hover-class="press-hover" :hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/msg-clear-ink2.svg" mode="aspectFit" />
          <text>清空</text>
        </view>
      </template>
    </app-page-head>

    <!-- 演示数据角标（56 计划 §5-Q3 甲：M1 无接口，展示原型示例数据） -->
    <view class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">当前展示原型示例数据，后续版本接入真实接口</text>
    </view>

    <view class="page-body" aria-label="浏览足迹">
      <text class="sec-title">今天</text>
      <view class="list-group" aria-label="今天的足迹">
        <view
          v-for="row in today"
          :key="row.label"
          class="list-row"
          :data-page="row.page"
          @tap="go(row.page)"
          hover-class="press-hover"
          :hover-stay-time="80"
        >
          <text class="list-row__label">{{ row.label }}</text>
          <text class="list-row__value num">{{ row.time }}</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="sec-title">11-16</text>
      <view class="list-group" aria-label="11-16 的足迹">
        <view
          v-for="row in day1116"
          :key="row.label"
          class="list-row"
          :data-page="row.page"
          @tap="go(row.page)"
          hover-class="press-hover"
          :hover-stay-time="80"
        >
          <text class="list-row__label">{{ row.label }}</text>
          <text class="list-row__value num">{{ row.time }}</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="xs muted">足迹仅本人可见，保留 90 天；关闭记录后不再产生新足迹。</text>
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
