<script lang="ts" setup>
/**
 * 心飞到家 · 夜间服务规则校验页（强制二选一提示）
 * 1:1 复刻 docs/prototypes/c-night-rule.html（结构 / 文案 / 素材）
 * 交互：点触发入口弹出提示；关闭 / 改约白天 收起并提示；继续预约 提示
 * 拆分：背景缩略与模态各自成组件（13 §19.2 页面 ≤400 行）。
 */
import { ref } from 'vue'
import BookingBackdrop from './_components/booking-backdrop.vue'
import NightRuleModal from './_components/night-rule-modal.vue'

defineOptions({ name: 'NightRulePage' })

definePage({
  style: {
    // 自绘页头（page-head），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '预约下单',
  },
})

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

/* 弹层默认隐藏（对齐原型：本页为弹窗触发页，点击入口才弹出）；关闭/改约白天隐藏 */
const modalVisible = ref(false)

function openModal() {
  modalVisible.value = true
}

function closeModal() {
  modalVisible.value = false
}

function handleClose() {
  closeModal()
  say('已返回时段选择')
}

function handleDaytime() {
  closeModal()
  say('已返回时段选择，请改约白天时段')
}

function handleContinue() {
  say('夜间服务已确认，按平台夜间规则加收并继续下单')
}

function handleBack() {
  uni.navigateBack({
    fail: () => uni.switchTab({ url: '/pages/index/index' }),
  })
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">预约下单</text>

    <BookingBackdrop @back="handleBack" />

    <!-- 弹窗触发入口（对齐原型：本页为触发页，点击后弹出夜间服务提示） -->
    <view class="night-trigger">
      <text class="night-trigger__hint">本页为弹窗触发页 · 预约时段落入 22:00-09:00 时弹出夜间服务提示</text>
      <view class="btn btn--primary night-trigger__btn" hover-class="press-hover" :hover-stay-time="80" @tap="openModal">
        <text>查看夜间服务提示</text>
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>

  <NightRuleModal
    v-if="modalVisible"
    @close="handleClose"
    @daytime="handleDaytime"
    @continue="handleContinue"
    @note="say('夜间服务期间一键报警全程可用，平台夜间安全值班已就位')"
  />
</template>

<style lang="scss" scoped>
/* 口径：docs/prototypes/c-night-rule.html <style> 16-65 行
 * 共享类（.app / .page-head--bare / .head-* / .avatar / .btn / .btn--primary）见全局样式。 */

/* ============ 弹窗触发入口（原型 .night-trigger） ============ */
.night-trigger {
  padding: var(--space-md) var(--page-gutter) var(--space-xl);
}

.night-trigger__hint {
  margin-bottom: var(--space-xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.night-trigger__btn {
  width: 100%;
}
</style>
