<script lang="ts" setup>
import { computed } from 'vue'
import type { ITrackTherapist } from '@/api/types/order'

/**
 * 履约信息卡：技师头像/姓名、服务与预约时段、服务地址、拨号与 IM 入口。
 * props：therapist 履约技师（可为空，空则不渲染本卡）、serviceName/duration 服务项与时长、
 *        appointTime 预约时间、addressSnapshot 地址快照（JSON 字符串或纯文本）
 * emits：contact 拨号、im IM 联系（M1 置灰口径，由页面提示）
 */
const props = defineProps<{
  therapist: ITrackTherapist | null
  serviceName: string
  duration: number
  appointTime: string
  addressSnapshot: string
}>()

const emit = defineEmits<{ contact: [], im: [] }>()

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

const sub = computed(() =>
  `${props.serviceName} ${props.duration} 分钟 · ${mdTime(props.appointTime)}`,
)

const timeRange = computed(() => {
  const start = hm(props.appointTime)
  if (!props.appointTime)
    return '-'
  const m = props.appointTime.match(/(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})/)
  if (!m)
    return start
  const end = new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]), Number(m[4]), Number(m[5]))
  end.setMinutes(end.getMinutes() + Number(props.duration || 0))
  return `${start} - ${String(end.getHours()).padStart(2, '0')}:${String(end.getMinutes()).padStart(2, '0')}`
})

// 地址快照可能是 JSON（{province,city,district,detail}），也可能是纯文本，两种都兜住
const addressText = computed(() => {
  if (!props.addressSnapshot)
    return '-'
  try {
    const snap = JSON.parse(props.addressSnapshot)
    return [snap.province, snap.city, snap.district, snap.detail].filter(Boolean).join('')
  }
  catch {
    return props.addressSnapshot
  }
})
</script>

<template>
  <view v-if="therapist" class="fulfill-card rise rise--d1" aria-label="履约信息">
    <view class="fulfill-top">
      <view class="avatar">
        <image :src="therapist.avatar || '/static/images/default-avatar.png'" mode="aspectFill" />
      </view>
      <view class="fulfill-who">
        <text class="fulfill-who__name">{{ therapist.name }}</text>
        <text class="fulfill-who__sub">{{ sub }}</text>
      </view>
      <view class="fulfill-actions">
        <view class="icon-btn" aria-label="虚拟号拨号联系技师" @tap="emit('contact')" hover-class="press-hover" :hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-phone.svg" mode="aspectFit" />
        </view>
        <view class="icon-btn" aria-label="IM 联系暂未开放，后续版本接入" @tap="emit('im')" hover-class="press-hover" :hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-im.svg" mode="aspectFit" />
        </view>
      </view>
    </view>
    <view class="fulfill-meta">
      <view>服务地址 <text class="b">{{ addressText }}</text></view>
      <view>预约时段 <text class="b">{{ timeRange }}</text></view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.fulfill-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.fulfill-top {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.fulfill-top .avatar {
  width: 48px;
  height: 48px;
}

.fulfill-who {
  flex: 1;
  min-width: 0;
}

.fulfill-who__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.fulfill-who__sub {
  display: block;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.fulfill-actions {
  display: flex;
  gap: var(--space-2xs);
}

.fulfill-actions .icon-btn {
  width: 34px;
  height: 34px;

  /* 热区：34×34 → 44×44（09 §1.4.18 透明 ::after 外扩，视觉零变化） */
  &::after {
    content: '';
    position: absolute;
    inset: -5px;
    border-radius: inherit;
  }
}

.fulfill-actions .icon-btn .icon {
  width: 18px;
  height: 18px;
}

.fulfill-meta {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-rule);
}

.fulfill-meta > view {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

/* 原型 <b> 走 app.css:9 strong,b{font-weight:600}，vue 用 .b 需显式补齐数字字体 */
.fulfill-meta .b {
  font-family: var(--font-num);
  font-weight: 600;
  color: var(--color-ink);
}
</style>
