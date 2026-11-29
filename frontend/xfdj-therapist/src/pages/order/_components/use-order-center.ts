/**
 * 订单中心数据与动作层：三数据源独立失败，核心动作共用提交锁。
 * 接口：08 §3.4 new-pool / dispatch-list / order/list；状态口径：25 §1.1。
 */
import type { IDispatchOrder } from '@/api/therapist/types'
import { computed, onBeforeUnmount, ref } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import {
  acceptOrder,
  arriveOrder,
  completeOrder,
  departOrder,
  extendOrder,
  getDispatchList,
  getMyOrders,
  getNewPool,
  grabOrder,
  rejectOrder,
  startOrder,
  userConfirmEnd,
} from '@/api/therapist/order'
import { ORDER_STATUS } from '@/api/therapist/types'
import { handleControlKeydown, handleControlKeyup } from '@/composables/use-control-keyboard'
import { asArray, formatPrice } from '@/utils'

type TabKey = 'pending' | 'doing' | 'done' | 'closed'

const tabs: { key: TabKey, label: string }[] = [
  { key: 'pending', label: '待处理' },
  { key: 'doing', label: '进行中' },
  { key: 'done', label: '已完成' },
  { key: 'closed', label: '已取消' },
]

export function useOrderCenter() {
  const activeTab = ref<TabKey>('pending')
  const newPool = ref<IDispatchOrder[]>([])
  const dispatchList = ref<IDispatchOrder[]>([])
  const myOrders = ref<IDispatchOrder[]>([])
  const loading = ref(false)
  const poolError = ref(false)
  const dispatchError = ref(false)
  const listError = ref(false)
  const actionPending = ref(false)
  let loadSequence = 0

  const hasLoadError = computed(() => poolError.value || dispatchError.value || listError.value)
  const allLoadFailed = computed(() => poolError.value && dispatchError.value && listError.value)

  const pendingList = computed(() => {
    const map = new Map<string, IDispatchOrder>()
    dispatchList.value.forEach(item => map.set(item.orderNo, item))
    newPool.value.forEach(item => map.set(item.orderNo, item))
    return Array.from(map.values())
  })

  function inTab(item: IDispatchOrder, key: TabKey): boolean {
    const s = item.status
    switch (key) {
      case 'doing': return s >= ORDER_STATUS.DEPARTED && s <= ORDER_STATUS.PENDING_CONFIRM
      case 'done': return s === ORDER_STATUS.COMPLETED || s === ORDER_STATUS.SETTLEMENT_PENDING || s === ORDER_STATUS.SETTLED
      case 'closed': return s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.CANCELLED
      default: return s === ORDER_STATUS.PENDING_ACCEPT || s === ORDER_STATUS.DISPATCHED
    }
  }

  const allOrders = computed(() => {
    const map = new Map<string, IDispatchOrder>()
    myOrders.value.forEach(item => map.set(item.orderNo, item))
    pendingList.value.forEach(item => map.set(item.orderNo, item))
    return Array.from(map.values())
  })

  const currentList = computed(() => allOrders.value.filter(item => inTab(item, activeTab.value)))

  function countOf(key: TabKey) {
    return allOrders.value.filter(item => inTab(item, key)).length
  }

  async function loadAll() {
    const requestId = ++loadSequence
    loading.value = true
    poolError.value = false
    dispatchError.value = false
    listError.value = false
    const [poolRes, dispatchRes, listRes] = await Promise.allSettled([
      getNewPool({ hideErrorToast: true }),
      getDispatchList({ hideErrorToast: true }),
      getMyOrders(undefined, 1, 50, { hideErrorToast: true }),
    ])
    if (requestId !== loadSequence)
      return
    if (poolRes.status === 'fulfilled')
      newPool.value = asArray<IDispatchOrder>(poolRes.value)
    else
      poolError.value = true
    if (dispatchRes.status === 'fulfilled')
      dispatchList.value = asArray<IDispatchOrder>(dispatchRes.value)
    else
      dispatchError.value = true
    if (listRes.status === 'fulfilled')
      myOrders.value = asArray<IDispatchOrder>(listRes.value?.list)
    else
      listError.value = true
    loading.value = false
  }

  onShow(() => {
    void loadAll()
  })

  onPullDownRefresh(async () => {
    await loadAll()
    uni.stopPullDownRefresh()
  })

  onBeforeUnmount(() => {
    loadSequence++
  })

  function switchTab(key: TabKey) {
    activeTab.value = key
  }

  function statusClass(status: number) {
    if (status === ORDER_STATUS.PENDING_ACCEPT || status === ORDER_STATUS.DISPATCHED)
      return 'tag tag--warn'
    if (status >= ORDER_STATUS.DEPARTED && status <= ORDER_STATUS.PENDING_CONFIRM)
      return 'tag tag--doing'
    if (status === ORDER_STATUS.COMPLETED || status === ORDER_STATUS.SETTLEMENT_PENDING || status === ORDER_STATUS.SETTLED)
      return 'tag tag--done'
    return 'tag tag--muted'
  }

  async function run(action: () => Promise<unknown>, successText: string, errorText?: string) {
    if (actionPending.value)
      return
    actionPending.value = true
    try {
      await action()
      if (successText)
        uni.showToast({ icon: 'none', title: successText })
      await loadAll()
    }
    catch {
      if (errorText)
        uni.showToast({ icon: 'none', title: errorText })
    }
    finally {
      actionPending.value = false
    }
  }

  function onAccept(item: IDispatchOrder) {
    if (actionPending.value)
      return
    uni.showModal({
      title: '确认接单',
      content: `确认接单 ${item.orderNo}？`,
      success: (res) => {
        if (res.confirm)
          void run(() => acceptOrder(item.orderNo), '接单成功')
      },
    })
  }

  function onGrab(item: IDispatchOrder) {
    void run(() => grabOrder(item.orderNo), '抢单成功')
  }

  function onReject(item: IDispatchOrder) {
    if (actionPending.value)
      return
    const reasons = ['路程太远', '时间冲突', '用户要求不合理']
    uni.showActionSheet({
      itemList: reasons,
      success: (res) => {
        void run(() => rejectOrder(item.orderNo, reasons[res.tapIndex]), '已拒单')
      },
    })
  }

  function onDepart(item: IDispatchOrder) {
    void run(() => departOrder(item.orderNo), '已出发')
  }

  function getLocation(): Promise<{ longitude: number, latitude: number }> {
    return new Promise((resolve, reject) => {
      uni.getLocation({
        type: 'gcj02',
        success: res => resolve({ longitude: res.longitude, latitude: res.latitude }),
        fail: err => reject(err),
      })
    })
  }

  function onArrive(item: IDispatchOrder) {
    void run(
      async () => arriveOrder(item.orderNo, await getLocation()),
      '到达打卡成功',
      '请开启定位后再打卡',
    )
  }

  function onStart(item: IDispatchOrder) {
    if (actionPending.value)
      return
    uni.showModal({
      title: '开始服务',
      content: '确认已到达并开始服务？',
      success: (res) => {
        if (res.confirm)
          void run(() => startOrder(item.orderNo), '服务已开始')
      },
    })
  }

  function onComplete(item: IDispatchOrder) {
    if (actionPending.value)
      return
    uni.showModal({
      title: '完成服务',
      content: '确认服务已完成？完成后将等待用户验收确认。',
      success: (res) => {
        if (res.confirm)
          void run(() => completeOrder(item.orderNo), '服务已完成')
      },
    })
  }

  function onExtend(item: IDispatchOrder) {
    if (actionPending.value)
      return
    const minutes = [15, 30, 45, 60, 90, 120, 180]
    uni.showActionSheet({
      itemList: minutes.map(m => `加钟 ${m} 分钟`),
      success: (res) => {
        const addMinutes = minutes[res.tapIndex]
        void run(async () => {
          const result = await extendOrder(item.orderNo, { addMinutes })
          uni.showModal({
            title: '加钟已发起',
            content: `追加 ${result.addMinutes} 分钟，补差价 ${formatPrice(result.amount, true)}，待用户确认支付后生效。`,
            showCancel: false,
          })
        }, '')
      },
    })
  }

  function onUserConfirmEnd(item: IDispatchOrder) {
    if (actionPending.value)
      return
    uni.showModal({
      title: '代用户确认验收',
      content: '确认代用户完成验收？该操作将推进订单至已完成。',
      success: (res) => {
        if (res.confirm)
          void run(() => userConfirmEnd(item.orderNo), '验收确认成功')
      },
    })
  }

  function callCustomer() {
    uni.showToast({ icon: 'none', title: '虚拟号通话暂未开放' })
  }

  function onSearch() {
    uni.showToast({ icon: 'none', title: '搜索用户暂未开放' })
  }

  return {
    tabs,
    activeTab,
    currentList,
    loading,
    hasLoadError,
    allLoadFailed,
    actionPending,
    countOf,
    loadAll,
    switchTab,
    statusClass,
    onAccept,
    onGrab,
    onReject,
    onDepart,
    onArrive,
    onStart,
    onComplete,
    onExtend,
    onUserConfirmEnd,
    callCustomer,
    onSearch,
    handleControlKeydown,
    handleControlKeyup,
  }
}
