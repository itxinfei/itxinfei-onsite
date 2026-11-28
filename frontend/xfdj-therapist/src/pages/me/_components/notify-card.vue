<script lang="ts" setup>
/**
 * 我的 · 消息通知中心（38 §6 ④）。
 *
 * 用途：6 项通知开关（订单 / 培训 / 评价 / 客诉 / 公告 / 短信），自带本地持久化。
 * props：无。状态自持：读写 uni storage 键 `therapist_notify_settings`（[key, on][]）。
 * 说明：M1 无 08 契约（38 §6 列为 M2），故仅本地态，不发请求、不发明接口。
 * 依赖令牌：style/tokens.scss；.card / .card-head / .card-title / .card-extra 由 style/app-shell.scss 提供。
 */
import { onMounted, ref } from 'vue'

const STORAGE_KEY = 'therapist_notify_settings'

interface INotifySwitch {
  key: string
  label: string
  desc: string
  on: boolean
}

const notifySwitches = ref<INotifySwitch[]>([
  { key: 'order', label: '订单通知', desc: '派单/接单提醒', on: true },
  { key: 'training', label: '培训通知', desc: '课程与考核提醒', on: true },
  { key: 'review', label: '评价通知', desc: '新评价与回复', on: true },
  { key: 'complaint', label: '客诉通知', desc: '工单进度提醒', on: true },
  { key: 'notice', label: '系统公告', desc: '平台公告', on: true },
  { key: 'sms', label: '短信通知', desc: '重要事项短信兜底', on: false },
])

function loadNotifySettings() {
  try {
    const raw = uni.getStorageSync(STORAGE_KEY) as string
    if (!raw)
      return
    const saved = JSON.parse(raw) as [string, boolean][]
    notifySwitches.value.forEach((item) => {
      const hit = saved.find(([key]) => key === item.key)
      if (hit)
        item.on = hit[1]
    })
  }
  catch {
    // 本地设置损坏时保持默认值
  }
}

function toggleNotify(item: INotifySwitch) {
  item.on = !item.on
  uni.setStorageSync(
    STORAGE_KEY,
    JSON.stringify(notifySwitches.value.map(s => [s.key, s.on])),
  )
  uni.showToast({ icon: 'none', title: `${item.label}已${item.on ? '开启' : '关闭'}` })
}

onMounted(loadNotifySettings)
</script>

<template>
  <view class="card">
    <view class="card-head">
      <text class="card-title">消息通知中心</text>
      <text class="card-extra">本地设置</text>
    </view>
    <view v-for="item in notifySwitches" :key="item.key" class="notify-row">
      <view class="notify-text">
        <text class="notify-label">{{ item.label }}</text>
        <text class="notify-desc">{{ item.desc }}</text>
      </view>
      <view
        class="switch"
        :class="{ 'switch--on': item.on }"
        role="switch"
        :aria-checked="item.on"
        :aria-label="`${item.label}开关`"
        tabindex="0"
        @click="toggleNotify(item)"
        @keydown.enter="toggleNotify(item)"
        @keyup.space.prevent="toggleNotify(item)"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        <view class="switch__knob" />
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.notify-row {
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  padding: var(--space-2xs) 0;
}
.notify-text {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
}
.notify-label {
  font-size: var(--text-sm);
  color: var(--color-ink);
}
.notify-desc {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.switch {
  flex: none;
  width: var(--switch-w);
  height: var(--switch-h);
  border-radius: var(--radius-pill);
  background: var(--color-paper-3);
  position: relative;
  transition: background 0.2s ease;
}
.switch--on {
  background: var(--color-accent);
}
.switch__knob {
  position: absolute;
  top: var(--space-3xs);
  left: var(--space-3xs);
  width: var(--switch-knob);
  height: var(--switch-knob);
  border-radius: var(--radius-pill);
  background: var(--color-paper);
  box-shadow: var(--shadow-card);
  transition: transform 0.2s ease;
}
.switch--on .switch__knob {
  transform: translateX(var(--switch-knob));
}
</style>
