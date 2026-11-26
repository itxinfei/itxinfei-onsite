<script lang="ts" setup>
/**
 * 心飞到家 · C 端选择服务场景页
 * 1:1 复刻 docs/prototypes/c-scene.html（结构 / 文案 / 素材）
 * 结构：服务场景单选 → 场景补充信息（随 scene_type 切换）→ 费用明细 → 确认
 * 交互：场景单选 + 切换对应补充表单 + 「其他」描述字数（≤30）+ 确认提示
 * 拆分：三张卡各自成组件（13 §19.2 页面 ≤400 行）。
 */
import { computed, ref } from 'vue'
import SceneFee from './_components/scene-fee.vue'
import SceneForm from './_components/scene-form.vue'
import SceneGrid from './_components/scene-grid.vue'

defineOptions({ name: 'ScenePage' })

definePage({
  style: {
    // 自绘页头（page-head），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '选择服务场景',
  },
})

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  // 原型 data-tip="返回预约下单"（无 data-page）
  say('返回预约下单')
}

/* ============ 场景单选 ============ */
const current = ref('1')
const desc = ref('')

/** 费用明细（原型示例数据；末行为实付汇总） */
const feeLines = [
  { label: '肩颈疏通 60 分钟', value: '¥158' },
  { label: '出行费（含场景加价）', value: '¥68' },
  { label: '实付', value: '¥226' },
]

const sceneLabel = computed(() => ({ '1': '家庭上门', '2': '酒店上门', '3': '写字楼', '4': '医院·康复', '5': '其他' }[current.value] ?? ''))

function handleConfirm() {
  if (current.value === '5' && desc.value.length === 0) {
    say('请填写场景描述（≤30 字）')
    return
  }
  say(`已确认场景：${sceneLabel.value}（scene_type=${current.value}）`)
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">选择服务场景</text>

    <app-page-head title="选择服务场景" @back="handleBack" />

    <SceneGrid v-model="current" class="rise" />
    <SceneForm v-model:desc="desc" :scene="current" class="rise rise--d1" />
    <SceneFee :lines="feeLines" class="rise rise--d2" />

    <view class="submit-bar rise rise--d3">
      <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="handleConfirm">
        <text>确认</text>
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<!-- 共享类（section--panel / sec-label / req / opt / sec-hint / input / textarea.input /
 * fee-line / submit-bar / btn--primary / page-head）均由 style/ 提供；
 * 入场动效走共享层 `.rise`，按压反馈走全局 `hover-class="press-hover"`，
 * 本页无私有样式（面板左右内边距 16 由共享层 `.section--panel` 保证）。 -->
