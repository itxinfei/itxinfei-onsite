<script lang="ts" setup>
import { computed } from 'vue'
import { ORDER_STATUS } from '@/api/types/order'
import type { ITrackPoint } from '@/api/types/order'

/**
 * 履约进度时间轴（4 节点固定：已接单/已到达/服务开始/服务结束）。
 * props：status 订单状态（决定节点态）、tracks 轨迹事件（取各节点实际时间）、
 *        appointTime 预约时间、duration 服务时长（用于算预计结束）
 * emits：无（纯展示）
 */
const props = defineProps<{
  status: number
  tracks: ITrackPoint[]
  appointTime: string
  duration: number
}>()

// "2026-10-26 19:00:00.000" -> "10-26 19:00"
function mdTime(s?: string | null) {
  if (!s)
    return ''
  const m = s.match(/(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})/)
  return m ? `${m[2]}-${m[3]} ${m[4]}:${m[5]}` : s
}

function hm(s?: string | null) {
  if (!s)
    return ''
  const m = s.match(/(\d{2}):(\d{2})/)
  return m ? `${m[1]}:${m[2]}` : s
}

const nodes = computed(() => {
  const s = props.status
  const at = (type: number) => mdTime(props.tracks.find(t => t.eventType === type)?.createdAt)
  const appoint = hm(props.appointTime)
  let end = appoint
  if (appoint) {
    const m = props.appointTime.match(/(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})/)
    if (m) {
      const d = new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]), Number(m[4]), Number(m[5]))
      d.setMinutes(d.getMinutes() + Number(props.duration || 0))
      end = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
    }
  }
  return [
    {
      key: 'accept',
      state: s >= ORDER_STATUS.DISPATCHED ? 'is-done' : 'is-pending',
      title: '技师已接单',
      time: at(0) || '等待接单',
    },
    {
      key: 'arrive',
      state: s >= ORDER_STATUS.ARRIVED ? 'is-done' : 'is-pending',
      title: '技师已到达',
      time: at(2) || '等待出发',
    },
    {
      key: 'start',
      state: s >= ORDER_STATUS.PENDING_CONFIRM ? 'is-done' : (s === ORDER_STATUS.IN_SERVICE ? 'is-now' : 'is-pending'),
      title: '服务开始',
      // 原型态 5 当前节点时间后缀「· 进行中」
      time: (() => {
        const t = at(3)
        if (t)
          return s === ORDER_STATUS.IN_SERVICE ? `${t} · 进行中` : t
        return s >= ORDER_STATUS.IN_SERVICE ? '进行中' : '等待开始'
      })(),
    },
    {
      key: 'end',
      state: s >= ORDER_STATUS.COMPLETED ? 'is-done' : 'is-pending',
      title: '服务结束',
      time: s >= ORDER_STATUS.COMPLETED ? (at(4) || '已完成') : `预计 ${end}`,
    },
  ]
})
</script>

<template>
  <view class="timeline-card rise rise--d3" aria-label="履约进度">
    <view class="step-track">
      <view
        v-for="node in nodes"
        :key="node.key"
        class="step-track__item"
        :class="node.state"
      >
        <view class="step-track__dot">
          <image v-if="node.state === 'is-done'" class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
          <image v-else-if="node.state === 'is-now'" class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
          <image v-else class="icon" src="/static/proto/icons/i-dot.svg" mode="aspectFit" />
        </view>
        <view class="step-track__body">
          <text class="step-track__title">{{ node.title }}</text>
          <text class="step-track__time">{{ node.time }}</text>
        </view>
      </view>
    </view>
  </view>
</template>
