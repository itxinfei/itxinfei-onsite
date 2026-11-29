/**
 * 「我的订单」列表的数据与动作层。
 *
 * 与 `order-display.ts` 的分工：这里只管状态（Tab、加载、演示回落）与动作分发，
 * 展示映射（封面/时间/标签/金额文案）全在 order-display 里，两处不重叠。
 *
 * 口径：56 计划 §5-Q2 甲 —— 列表走真实接口，未登录/失败回落演示数据；
 * 演示态下不进入真实业务页，只给提示（与 review/list 演示态口径一致）。
 */
import { computed, onMounted, ref } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { cancelOrder, confirmStart, getOrderDetail, getOrderList } from '@/api/order'
import { ORDER_STATUS } from '@/api/types/order'
import { callTherapist } from '@/utils/contact'
import { allowGuest } from '@/utils/guest'
import { useTokenStore } from '@/stores/token'
import { DEMO_ORDERS } from './demo-orders'
import { inGroup } from './order-display'
import type { ActionKey, FootAction, OrderItem, TabKey } from './order-display'

export function useOrderList(tip: (msg: string) => void) {
  const tokenStore = useTokenStore()

  const activeTab = ref<TabKey>('all')
  const allOrders = ref<OrderItem[]>([])
  const loading = ref(false)
  const loadError = ref(false)
  /** true = 当前渲染的是原型示例数据（未登录，或已登录但接口失败） */
  const isDemo = ref(false)
  // 防重复提交：确认验收接口调用期间锁定该订单（54 报告 U-P1-10）
  const confirmingOrderNo = ref('')

  const filteredOrders = computed(() => allOrders.value.filter(o => inGroup(o, activeTab.value)))

  function tabCount(key: TabKey): number {
    return allOrders.value.filter(o => inGroup(o, key)).length
  }

  function useDemo(reason: string) {
    allOrders.value = DEMO_ORDERS as unknown as OrderItem[]
    isDemo.value = true
    loadError.value = false
    console.warn('订单列表回落原型示例数据：', reason)
  }

  async function loadData() {
    if (!tokenStore.hasLogin && !allowGuest()) {
      useDemo('未登录')
      return
    }
    loading.value = true
    loadError.value = false
    try {
      allOrders.value = await getOrderList(undefined, { hideErrorToast: true })
      isDemo.value = false
    }
    catch (err) {
      console.error('加载订单列表失败', err)
      useDemo('接口不可用')
      tip('订单列表加载失败，已显示示例订单')
    }
    finally {
      loading.value = false
    }
  }

  function switchTab(key: TabKey) {
    activeTab.value = key
  }

  // ---- 卡片脚部动作 ----
  function footActions(o: OrderItem): FootAction[] {
    const s = o.status
    const detail: FootAction = { key: 'detail', text: '查看进度', variant: 'quiet' }
    const contact: FootAction = { key: 'contact', text: '联系技师', variant: 'primary' }
    const pay: FootAction = { key: 'pay', text: '立即支付', variant: 'primary' }
    const refund: FootAction = { key: 'refund', text: '申请退款', variant: 'quiet' }
    const confirm: FootAction = { key: 'confirm', text: '确认验收', variant: 'primary' }
    const review: FootAction = { key: 'review', text: '去评价', variant: 'primary' }
    // O-114：已评价订单不再引导重复提交（原口径对已完成单一律显示「去评价」，点击后提交被后端拒）
    const reviewed: FootAction = { key: 'reviewed', text: '已评价', variant: 'quiet' }
    const service: FootAction = { key: 'service', text: '联系客服', variant: 'primary' }
    const extend: FootAction = { key: 'extend', text: '加钟', variant: 'quiet' }
    const cancel: FootAction = { key: 'cancel', text: '取消', variant: 'quiet' }

    if (s === ORDER_STATUS.PENDING_PAY)
      return [cancel, pay]
    if (s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.DEPARTED)
      return [detail, contact]
    if (s === ORDER_STATUS.ARRIVED || s === ORDER_STATUS.IN_SERVICE)
      return [extend, contact]
    if (s === ORDER_STATUS.PENDING_CONFIRM)
      return [confirm, refund]
    if (s === ORDER_STATUS.COMPLETED)
      return [o.reviewed ? reviewed : review, refund]
    if (s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.REFUNDED)
      return [detail, service]
    return []
  }

  // ---- 动作 ----
  /** 演示态下不进入真实业务页，仅提示（与 review/list 演示态口径一致） */
  function guardDemo(): boolean {
    if (!isDemo.value)
      return false
    tip('当前为演示数据，登录后查看真实订单')
    return true
  }

  function goDetail(orderNo: string) {
    if (guardDemo())
      return
    uni.navigateTo({ url: `/pages/order/detail?orderNo=${orderNo}` })
  }

  function goPay(orderNo: string) {
    if (guardDemo())
      return
    uni.navigateTo({ url: `/pages/order/pay?orderNo=${encodeURIComponent(orderNo)}` })
  }

  async function goReview(orderNo: string) {
    if (guardDemo())
      return
    try {
      const detail = await getOrderDetail(orderNo)
      uni.navigateTo({
        url: `/pages/review/submit?orderId=${encodeURIComponent(detail.orderId)}&orderNo=${encodeURIComponent(orderNo)}`,
      })
    }
    catch (err) {
      console.error('加载评价订单失败', err)
      tip('订单信息加载失败，请稍后重试')
    }
  }

  async function handleConfirm(o: OrderItem) {
    if (guardDemo())
      return
    if (confirmingOrderNo.value)
      return
    confirmingOrderNo.value = o.orderNo
    try {
      await confirmStart(o.orderNo)
      tip('已确认开始验收')
      loadData()
    }
    catch (err) {
      console.error('确认验收失败', err)
    }
    finally {
      confirmingOrderNo.value = ''
    }
  }

  function handleCancel(o: OrderItem) {
    if (guardDemo())
      return
    uni.showModal({
      title: '取消订单',
      editable: true,
      placeholderText: '请填写取消原因',
      success: async (res) => {
        if (!res.confirm)
          return
        try {
          await cancelOrder(o.orderNo, res.content || '用户取消')
          tip('订单已取消')
          loadData()
        }
        catch (err) {
          console.error('取消订单失败', err)
        }
      },
    })
  }

  /** 卡片脚部动作分发（卡片只上报 key，业务留在这里） */
  function runAction(o: OrderItem, key: ActionKey) {
    switch (key) {
      case 'detail': return goDetail(o.orderNo)
      case 'pay': return goPay(o.orderNo)
      case 'review': return goReview(o.orderNo)
      case 'refund': return goDetail(o.orderNo)
      case 'confirm': return handleConfirm(o)
      case 'cancel': return handleCancel(o)
      case 'reviewed': return tip('该订单已完成评价')
      case 'service': return tip('在线客服暂未开放，后续版本接入')
      case 'extend': return tip('加钟由技师发起，请在订单详情等待技师发起后确认')
      case 'contact':
        if (guardDemo())
          return
        return callTherapist(o.orderNo)
    }
  }

  onMounted(loadData)
  onShow(loadData)
  onPullDownRefresh(async () => {
    await loadData()
    uni.stopPullDownRefresh()
  })

  return {
    activeTab,
    allOrders,
    filteredOrders,
    loading,
    loadError,
    isDemo,
    confirmingOrderNo,
    tabCount,
    switchTab,
    loadData,
    footActions,
    runAction,
    goDetail,
  }
}
