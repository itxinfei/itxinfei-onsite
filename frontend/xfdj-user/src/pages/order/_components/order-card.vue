<script lang="ts" setup>
/**
 * 订单卡（原型 app.css `.order-card`，c-order-list.html 内联变体）。
 *
 * props: order（列表项，演示数据或真实数据）、actions（脚部动作，可为空）
 * emits: open(orderNo) —— 点卡片主体；act({ key, order }) —— 点某个脚部动作
 * 依赖：共享类 `.order-card*` / `.meta-row` / `.avatar` / `.tag` / `.btn`（style/ 全局），
 *      本组件不含任何私有样式。
 */
import { formatPrice } from '@/utils'
import {
  type FootAction,
  type OrderItem,
  amountLabel,
  avatarTextOf,
  coverOf,
  mdTime,
  tagClass,
  techTextOf,
} from './order-display'

const props = withDefaults(defineProps<{
  order: OrderItem
  actions?: FootAction[]
}>(), { actions: () => [] })

const emit = defineEmits<{
  open: [orderNo: string]
  act: [payload: { key: FootAction['key'], order: OrderItem }]
}>()

function onAct(key: FootAction['key']) {
  emit('act', { key, order: props.order })
}
</script>

<template>
  <view
    class="order-card"
    @tap="emit('open', order.orderNo)"
    hover-class="press-hover"
    :hover-stay-time="80"
  >
    <view class="order-card__top">
      <view class="order-card__cover">
        <image :src="coverOf(order)" lazy-load mode="aspectFill" />
      </view>
      <view class="order-card__head">
        <text class="order-card__name">{{ order.serviceName || '服务订单' }}</text>
        <view class="order-card__tech">
          <text class="avatar avatar--sm">{{ avatarTextOf(order) }}</text>
          {{ techTextOf(order) }}
        </view>
      </view>
      <text v-if="tagClass(order.status)" class="tag order-card__status" :class="tagClass(order.status)">{{ order.statusLabel }}</text>
    </view>

    <view class="order-card__meta">
      <view class="meta-row">
        <text class="meta-label">预约时间</text><text class="meta-val">{{ mdTime(order.appointTime) }}</text>
      </view>
      <view class="meta-row">
        <text class="meta-label">订单号</text><text class="meta-val">{{ order.orderNo }}</text>
      </view>
      <view class="meta-row">
        <text class="meta-label">{{ amountLabel(order.status) }}</text><text class="meta-val is-num">{{ formatPrice(order.payAmount, true) }}</text>
      </view>
    </view>

    <view v-if="actions.length" class="order-card__foot">
      <view
        v-for="act in actions"
        :key="act.text"
        class="btn"
        :class="act.variant === 'primary' ? 'btn--primary' : 'btn--quiet'"
        @tap.stop="onAct(act.key)"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        {{ act.text }}
      </view>
    </view>
  </view>
</template>
