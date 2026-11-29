<script lang="ts" setup>
/**
 * 订单卡动作区：按 25 §1.1 状态展示操作，提交期间统一锁定并提供 Enter / Space 激活。
 */
import type { IDispatchOrder } from '@/api/therapist/types'
import { ORDER_STATUS } from '@/api/therapist/types'
import { handleControlKeydown, handleControlKeyup } from '@/composables/use-control-keyboard'

const props = defineProps<{
  item: IDispatchOrder
  pending: boolean
  accept: (item: IDispatchOrder) => void
  grab: (item: IDispatchOrder) => void
  reject: (item: IDispatchOrder) => void
  depart: (item: IDispatchOrder) => void
  arrive: (item: IDispatchOrder) => void
  start: (item: IDispatchOrder) => void
  complete: (item: IDispatchOrder) => void
  extend: (item: IDispatchOrder) => void
  confirmEnd: (item: IDispatchOrder) => void
  contact: () => void
}>()

function activate(event: KeyboardEvent, action: () => void) {
  handleControlKeydown(event, action)
}

function activateOnKeyup(event: KeyboardEvent, action: () => void) {
  handleControlKeyup(event, action)
}
</script>

<template>
  <view class="actions" :aria-busy="pending">
    <template v-if="item.status === ORDER_STATUS.PENDING_ACCEPT">
      <view
        class="btn btn--ghost"
        :class="{ 'btn--disabled': pending }"
        role="button"
        :tabindex="pending ? -1 : 0"
        :aria-disabled="pending"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="reject(item)"
        @keydown="activate($event, () => reject(item))"
        @keyup="activateOnKeyup($event, () => reject(item))"
      >
        拒绝
      </view>
      <view
        class="btn btn--primary"
        :class="{ 'btn--disabled': pending }"
        role="button"
        :tabindex="pending ? -1 : 0"
        :aria-disabled="pending"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="grab(item)"
        @keydown="activate($event, () => grab(item))"
        @keyup="activateOnKeyup($event, () => grab(item))"
      >
        立即抢单
      </view>
    </template>
    <template v-else-if="item.status === ORDER_STATUS.DISPATCHED">
      <view
        class="btn btn--ghost"
        :class="{ 'btn--disabled': pending }"
        role="button"
        :tabindex="pending ? -1 : 0"
        :aria-disabled="pending"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="reject(item)"
        @keydown="activate($event, () => reject(item))"
        @keyup="activateOnKeyup($event, () => reject(item))"
      >
        拒绝
      </view>
      <view
        class="btn btn--ghost"
        :class="{ 'btn--disabled': pending }"
        role="button"
        :tabindex="pending ? -1 : 0"
        :aria-disabled="pending"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="accept(item)"
        @keydown="activate($event, () => accept(item))"
        @keyup="activateOnKeyup($event, () => accept(item))"
      >
        接单确认
      </view>
      <view
        class="btn btn--primary"
        :class="{ 'btn--disabled': pending }"
        role="button"
        :tabindex="pending ? -1 : 0"
        :aria-disabled="pending"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="depart(item)"
        @keydown="activate($event, () => depart(item))"
        @keyup="activateOnKeyup($event, () => depart(item))"
      >
        我已出发
      </view>
    </template>
    <template v-else-if="item.status === ORDER_STATUS.DEPARTED">
      <view
        class="btn btn--ghost"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="contact"
        @keydown="activate($event, contact)"
        @keyup="activateOnKeyup($event, contact)"
      >
        联系用户
      </view>
      <view
        class="btn btn--primary"
        :class="{ 'btn--disabled': pending }"
        role="button"
        :tabindex="pending ? -1 : 0"
        :aria-disabled="pending"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="arrive(item)"
        @keydown="activate($event, () => arrive(item))"
        @keyup="activateOnKeyup($event, () => arrive(item))"
      >
        到达打卡
      </view>
    </template>
    <template v-else-if="item.status === ORDER_STATUS.ARRIVED">
      <view
        class="btn btn--ghost"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="contact"
        @keydown="activate($event, contact)"
        @keyup="activateOnKeyup($event, contact)"
      >
        联系用户
      </view>
      <view
        class="btn btn--primary"
        :class="{ 'btn--disabled': pending }"
        role="button"
        :tabindex="pending ? -1 : 0"
        :aria-disabled="pending"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="start(item)"
        @keydown="activate($event, () => start(item))"
        @keyup="activateOnKeyup($event, () => start(item))"
      >
        开始服务
      </view>
    </template>
    <template v-else-if="item.status === ORDER_STATUS.IN_SERVICE">
      <view
        class="btn btn--ghost"
        :class="{ 'btn--disabled': pending }"
        role="button"
        :tabindex="pending ? -1 : 0"
        :aria-disabled="pending"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="extend(item)"
        @keydown="activate($event, () => extend(item))"
        @keyup="activateOnKeyup($event, () => extend(item))"
      >
        加钟
      </view>
      <view
        class="btn btn--primary"
        :class="{ 'btn--disabled': pending }"
        role="button"
        :tabindex="pending ? -1 : 0"
        :aria-disabled="pending"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="complete(item)"
        @keydown="activate($event, () => complete(item))"
        @keyup="activateOnKeyup($event, () => complete(item))"
      >
        服务完成
      </view>
    </template>
    <template v-else-if="item.status === ORDER_STATUS.PENDING_CONFIRM">
      <view
        class="btn btn--ghost"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="contact"
        @keydown="activate($event, contact)"
        @keyup="activateOnKeyup($event, contact)"
      >
        联系用户
      </view>
      <view
        class="btn btn--primary"
        :class="{ 'btn--disabled': pending }"
        role="button"
        :tabindex="pending ? -1 : 0"
        :aria-disabled="pending"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="confirmEnd(item)"
        @keydown="activate($event, () => confirmEnd(item))"
        @keyup="activateOnKeyup($event, () => confirmEnd(item))"
      >
        代用户确认
      </view>
    </template>
  </view>
</template>

<style lang="scss" scoped>
.actions {
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: var(--rule-hair) solid var(--color-rule);
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-snug);
}
</style>
