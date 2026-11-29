import { computed, ref } from 'vue'
import type { Ref } from 'vue'
import { cancelOrder, confirmEnd, urgeOrder } from '@/api/order'
import type { IOrderDetail } from '@/api/types/order'
import { ORDER_STATUS } from '@/api/types/order'
import { callTherapist } from '@/utils/contact'
import type { IActionBtn } from './types'

/**
 * 订单详情的按钮清单与点击动作（从 detail.vue 抽出，页面只负责装配）。
 * 依赖由页面注入：orderNo / detail / demoGuard / say / reload / openRefund。
 * 按钮按 25 状态机分态返回；5/6 两组口径对齐 c-order-detail.html，其余态按状态机扩展。
 */
export interface OrderActionsDeps {
  orderNo: Ref<string>
  detail: Ref<IOrderDetail | null>
  demoGuard: () => boolean
  say: (msg: string) => void
  reload: () => void
  openRefund: () => void
}

export function useOrderActions(deps: OrderActionsDeps) {
  // 防重复提交：催单接口调用期间锁定（54 报告 U-P1-10）
  const urging = ref(false)

  function goPay() {
    if (deps.demoGuard())
      return
    uni.navigateTo({ url: `/pages/order/pay?orderNo=${encodeURIComponent(deps.orderNo.value)}` })
  }

  function handleBack() {
    uni.navigateBack()
  }

  function handleContact() {
    if (deps.demoGuard())
      return
    void callTherapist(deps.orderNo.value)
  }

  function handleIm() {
    deps.say('IM 联系暂未开放，后续版本接入')
  }

  function handleExtend() {
    // 05 §7 第 7 批：商户代客发起加钟不做；extend 仅技师侧发起，C 端走 extend-confirm 补差
    deps.say('加钟由技师发起，请等待技师操作')
  }

  function handleTicket() {
    deps.say('提交安全工单并通知紧急联系人')
  }

  function handleService() {
    deps.say('在线客服暂未开放，后续版本接入')
  }

  function goReview() {
    const d = deps.detail.value
    if (!d || deps.demoGuard())
      return
    uni.navigateTo({
      url: `/pages/review/submit?orderId=${d.orderId}&orderNo=${deps.orderNo.value}&serviceName=${encodeURIComponent(d.serviceName)}`,
    })
  }

  async function handleCancel() {
    if (deps.demoGuard())
      return
    uni.showModal({
      title: '取消订单',
      content: '确定取消该订单吗？未支付订单取消无需退款。',
      editable: true,
      placeholderText: '请输入取消原因',
      success: async (res) => {
        if (res.confirm) {
          const reason = res.content || '用户主动取消'
          try {
            await cancelOrder(deps.orderNo.value, reason)
            uni.showToast({ title: '订单已取消', icon: 'success' })
            deps.reload()
          }
          catch (err) {
            console.error('取消失败', err)
          }
        }
      },
    })
  }

  async function handleUrge() {
    if (urging.value || deps.demoGuard())
      return
    urging.value = true
    try {
      const res = await urgeOrder(deps.orderNo.value)
      uni.showToast({
        title: res.urgeCount > 1 ? `已催单${res.urgeCount}次` : '催单成功',
        icon: 'success',
      })
    }
    catch (err) {
      console.error('催单失败', err)
    }
    finally {
      urging.value = false
    }
  }

  async function handleConfirm() {
    if (deps.demoGuard())
      return
    uni.showModal({
      title: '确认完成',
      content: '确认本次服务已完成？',
      success: async (res) => {
        if (res.confirm) {
          try {
            // 08 §2.5：confirm-end 幂等兜底（confirm_status=0 自动补发 confirm-start），6/6a 语义等价
            await confirmEnd(deps.orderNo.value)
            uni.showToast({ title: '服务已完成', icon: 'success' })
            deps.reload()
          }
          catch (err) {
            console.error('确认完成失败', err)
          }
        }
      },
    })
  }

  const buttons = computed<IActionBtn[]>(() => {
    const s = deps.detail.value?.status ?? -1
    const quiet = 'btn btn--quiet'
    if (s === ORDER_STATUS.PENDING_PAY)
      return [{ key: 'pay', label: '去支付', cls: 'btn btn--block-primary', handler: goPay }, { key: 'cancel', label: '取消订单', cls: quiet, handler: handleCancel }]
    if (s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.DEPARTED)
      return [{ key: 'urge', label: '催单', cls: quiet, handler: handleUrge }, { key: 'cancel', label: '取消订单', cls: quiet, handler: handleCancel }]
    if (s === ORDER_STATUS.ARRIVED)
      return [{ key: 'contact', label: '联系技师', cls: quiet, handler: handleContact }, { key: 'refund', label: '申请退款', cls: quiet, handler: deps.openRefund }]
    if (s === ORDER_STATUS.IN_SERVICE)
      return [{ key: 'contact', label: '联系技师', cls: quiet, handler: handleContact }, { key: 'extend', label: '加钟 +30min', cls: 'btn btn--block-warn', handler: handleExtend }]
    if (s === ORDER_STATUS.PENDING_CONFIRM)
      return [{ key: 'confirm', label: '确认完成', cls: 'btn btn--block-primary', handler: handleConfirm }, { key: 'refund', label: '申请退款', cls: quiet, handler: deps.openRefund }]
    if (s === ORDER_STATUS.COMPLETED)
      return [{ key: 'review', label: '去评价', cls: 'btn btn--block-primary', handler: goReview }, { key: 'refund', label: '申请退款', cls: quiet, handler: deps.openRefund }]
    if (s >= ORDER_STATUS.SETTLEMENT_PENDING && s <= ORDER_STATUS.REFUNDED)
      return [{ key: 'refund', label: '申请退款', cls: quiet, handler: deps.openRefund }, { key: 'ticket', label: '客服工单', cls: quiet, handler: handleTicket }]
    if (s === ORDER_STATUS.CANCELLED)
      return []
    return [{ key: 'service', label: '联系客服', cls: quiet, handler: handleService }]
  })

  return {
    buttons,
    handleBack,
    handleContact,
    handleIm,
    handleService,
    handleTicket,
  }
}
