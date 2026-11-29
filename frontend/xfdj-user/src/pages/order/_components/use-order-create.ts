import { allowGuest } from '@/utils/guest'
/**
 * 预约下单页（确认订单）的数据与动作层。
 * 把「取数 / 试算 / 时段构建 / 提交」从页面模板里拆开，页面只留编排与渲染。
 * 契约来源：08 §2.2 service/list、§2.3 therapist/schedule、§2.5 order/calc、order/create；
 * 时段矩阵口径见 30 §3.2.1-3.2.2。
 */
import type { IScheduleDay, IScheduleSlot, ITherapistDetail, ITherapistService } from '@/api/types/therapist'
import type { IOrderCalcResp, IOrderCreateResp } from '@/api/types/order'
import type { IUserAddress } from '@/api/address'
import type { IUserServiceItem } from '@/api/service'
import type { ScheduleDayOption } from '@/utils/schedule'
import { computed, ref, watch } from 'vue'
import { getAddressList } from '@/api/address'
import { calcOrder, createOrder } from '@/api/order'
import { getServiceList } from '@/api/service'
import { getTherapistDetail, getTherapistSchedule, getTherapistServices } from '@/api/therapist'
import { useTokenStore } from '@/stores/token'
import { useRealNameGuard } from '@/hooks/useRealNameGuard'
import { formatPrice } from '@/utils'
import { buildScheduleDays } from '@/utils/schedule'

export interface IPrepareResult {
  /** 缺参数，页面应提示后返回上一页 */
  abort?: boolean
  /** 未登录，页面应 redirectTo 该地址 */
  redirect?: string
}

export function useOrderCreate() {
  const tokenStore = useTokenStore()
  const { ensureRealName } = useRealNameGuard()

  const therapistId = ref('')
  /** 平台派单模式：由项目详情进入（无指定技师）——08 §2.5 create 的 therapistId 本就可选 */
  const therapistMode = ref(true)
  const detail = ref<ITherapistDetail | null>(null)
  const services = ref<ITherapistService[]>([])
  const selectedServiceId = ref('')
  const userRemark = ref('')

  const schedule = ref<IScheduleDay | null>(null)
  /** 排班日期条（近 7 天，本地生成；date=yyyy-MM-dd 供 08 §2.3 排班接口使用） */
  const days = ref<ScheduleDayOption[]>([])
  const activeDate = ref('')
  const selectedSlot = ref<IScheduleSlot | null>(null)
  const scheduleLoading = ref(false)

  const addressList = ref<IUserAddress[]>([])
  const selectedAddressId = ref('')

  const calcResult = ref<IOrderCalcResp | null>(null)
  const calcLoading = ref(false)
  const agreed = ref(false)
  const submitting = ref(false)

  const toastRef = ref<{ show: (text: string) => void } | null>(null)

  function say(msg: string) {
    toastRef.value?.show(msg)
  }

  // ============ 计算属性 ============
  const selectedService = computed(() => {
    return services.value.find(s => s.serviceId === selectedServiceId.value) || null
  })

  const selectedAddress = computed(() => {
    return addressList.value.find(a => a.id === selectedAddressId.value) || null
  })

  const remarkCount = computed(() => userRemark.value.length)

  // 完整预约时间 yyyy-MM-dd HH:mm:ss
  const appointTimeFull = computed(() => {
    if (!activeDate.value || !selectedSlot.value)
      return ''
    return `${activeDate.value} ${selectedSlot.value.start}:00`
  })

  const canQuote = computed(() => !!selectedService.value && !!selectedSlot.value && !!selectedAddress.value)
  const canSubmit = computed(() => canQuote.value && agreed.value && !submitting.value)

  // 服务封面（无数据时用原型静态图，保证首屏 1:1）
  const serviceCover = computed(() => {
    const n = selectedService.value?.name || ''
    if (n.includes('肩颈'))
      return '/static/proto/deals/deal-shoulder.jpg'
    if (n.includes('泰式') || n.toUpperCase().includes('SPA'))
      return '/static/proto/deals/deal-thai.jpg'
    if (n.includes('脊柱') || n.includes('经络'))
      return '/static/proto/deals/deal-spine.jpg'
    return '/static/proto/deals/deal-tuina.jpg'
  })

  const serviceInfo = computed(() => {
    const duration = selectedService.value?.durationMin ?? 60
    return {
      name: selectedService.value?.name || '中式全身推拿',
      meta: `${duration} 分钟 · 肩颈重点`,
      tech: therapistMode.value ? (detail.value?.name || '王师傅') : '平台派单',
      duration,
    }
  })

  const contactInfo = computed(() => {
    const addr = selectedAddress.value
    return {
      phone: addr?.mobile || '138****0000',
      address: addr ? addressText(addr) : '武汉市江汉区青年路 88 号 3 栋 16-2',
      name: addr?.name || '王先生',
    }
  })

  const timeInfo = computed(() => {
    const date = activeDate.value || '2026-11-16'
    const wd = weekdayLabel(new Date(`${date}T00:00:00`))
    const time = selectedSlot.value ? selectedSlot.value.start : '14:30'
    return { date, time: `${wd} ${time}` }
  })

  // 费用明细：试算成功用真实值，否则用原型静态占位（首屏 1:1）
  const costItems = computed(() => {
    if (calcResult.value) {
      return [
        { label: '项目费', value: `¥${formatPrice(calcResult.value.amount)}`, discount: false },
        { label: '出行费', value: `¥${formatPrice(calcResult.value.travelFee)}`, discount: false },
        { label: '优惠券', value: `-¥${formatPrice(calcResult.value.discountAmount)}`, discount: true },
      ]
    }
    return [
      { label: '项目费', value: '¥218', discount: false },
      { label: '出行费（预估 0.8km × 10 元/km）', value: '¥8', discount: false },
      { label: '优惠券', value: '-¥0', discount: true },
    ]
  })

  const payAmount = computed(() => {
    return calcResult.value ? `¥${formatPrice(calcResult.value.payAmount)}` : '¥226'
  })

  /** 当日可选时段（未拉到时为空数组，交 schedule-picker 显示加载/空态） */
  const slots = computed(() => schedule.value?.slots ?? [])

  // ============ 数据加载 ============
  async function loadDetail() {
    try {
      detail.value = await getTherapistDetail(therapistId.value)
    }
    catch (e) {
      console.error('技师详情加载失败:', e)
    }
  }

  /** 回填服务列表并校正选中项：指定 id 不在结果内则回落首项（两种取数口径共用） */
  function fillServices(list: ITherapistService[], wantId: string) {
    services.value = list
    if (wantId && list.some(s => s.serviceId === wantId))
      return
    selectedServiceId.value = list[0]?.serviceId ?? ''
  }

  async function loadServices() {
    try {
      fillServices(await getTherapistServices(therapistId.value), selectedServiceId.value)
    }
    catch (e) {
      console.error('服务项目加载失败:', e)
    }
  }

  /**
   * 平台派单模式取服务：08 §2.2 `GET /api/v1/user/service/list`。
   * 映射为 ITherapistService 同构形状，复用服务卡 / 试算 / 下单全部既有逻辑。
   */
  async function loadPlatformServices() {
    try {
      const list: IUserServiceItem[] = await getServiceList()
      fillServices(list.map(item => ({
        serviceId: item.id,
        name: item.name,
        defaultPrice: item.price,
        customPrice: null,
        effectivePrice: item.price,
        durationMin: item.durationMin,
        isVisible: 1,
      })), selectedServiceId.value)
    }
    catch (e) {
      console.error('平台服务项目加载失败:', e)
    }
  }

  async function loadSchedule(date: string) {
    scheduleLoading.value = true
    try {
      schedule.value = await getTherapistSchedule(therapistId.value, date)
    }
    catch (e) {
      console.error('排班加载失败:', e)
      schedule.value = null
    }
    finally {
      scheduleLoading.value = false
    }
  }

  async function loadAddresses() {
    try {
      addressList.value = await getAddressList()
      const defaultAddr = addressList.value.find(a => a.isDefault === 1)
      selectedAddressId.value = defaultAddr?.id || addressList.value[0]?.id || ''
    }
    catch (e) {
      console.error('地址簿加载失败:', e)
    }
  }

  // 试算请求序号：切换选择时只接收最后一次响应，防旧请求晚返回覆盖新金额
  let calcSeq = 0

  async function loadCalc() {
    if (!canQuote.value)
      return
    const seq = ++calcSeq
    calcLoading.value = true
    try {
      const result = await calcOrder({
        serviceId: selectedService.value!.serviceId,
        // 平台派单模式不传 therapistId（08 §2.5 该字段可选；空串会导致后端 Long 转换失败）
        therapistId: therapistMode.value ? therapistId.value : undefined,
        appointTime: appointTimeFull.value,
        addressId: selectedAddress.value!.id,
        durationMinutes: selectedService.value!.durationMin,
      })
      if (seq === calcSeq)
        calcResult.value = result
    }
    catch (e) {
      if (seq === calcSeq)
        console.error('费用试算失败:', e)
    }
    finally {
      if (seq === calcSeq)
        calcLoading.value = false
    }
  }

  /**
   * 无指定技师时的标准可约时段（30 §3.2.2：30min 颗粒度、09:00-22:00；M1 夜间恒关、不加价）。
   * 当天仅保留「当前时间 + 2h」之后的时段（30 §3.2.1 校验 B2）。不发明接口——本地生成后走既有
   * create 契约（therapistId 可选）。
   */
  function buildStandardSlots(date: string): IScheduleSlot[] {
    const slots: IScheduleSlot[] = []
    const now = new Date()
    const minMinute = date === formatDate(now) ? now.getHours() * 60 + now.getMinutes() + 120 : 0
    for (let m = 9 * 60; m < 22 * 60; m += 30) {
      if (m < minMinute)
        continue
      const pad = (n: number) => String(n).padStart(2, '0')
      slots.push({
        start: `${pad(Math.floor(m / 60))}:${pad(m % 60)}`,
        end: `${pad(Math.floor((m + 30) / 60))}:${pad((m + 30) % 60)}`,
        available: 1,
      })
    }
    return slots
  }

  // 切换日期：清空旧时段并按新日期取时段（直达进入本页时也可选时段，O-112）
  watch(activeDate, (date) => {
    selectedSlot.value = null
    if (therapistMode.value) {
      loadSchedule(date)
      return
    }
    // 平台派单无排班接口可拉，用标准时段矩阵（30 §3.2.2）
    scheduleLoading.value = true
    schedule.value = { date, slots: buildStandardSlots(date) }
    scheduleLoading.value = false
  })

  // 监听具体选择而非 canQuote 布尔：齐备后再切换服务/时段/地址也必须重新试算，
  // 否则显示金额停留在旧选择、提交却用新 ID（watch 布尔只会在 false→true 跳变时触发一次）
  watch(
    [selectedServiceId, selectedSlot, selectedAddressId],
    () => {
      if (canQuote.value)
        loadCalc()
    },
  )

  function handlePick(payload: { date: string, slot: IScheduleSlot }) {
    activeDate.value = payload.date
    selectedSlot.value = payload.slot
  }

  function handleToggleAgree() {
    agreed.value = !agreed.value
  }

  async function handleSubmit() {
    if (!agreed.value) {
      say('请先勾选同意用户服务协议与隐私政策')
      return
    }
    if (!canSubmit.value)
      return
    // 下单前实名强校验（30 §1.3.1）：未实名弹拦截窗并中止建单
    if (!(await ensureRealName()))
      return
    submitting.value = true
    try {
      const res: IOrderCreateResp = await createOrder({
        serviceId: selectedService.value!.serviceId,
        therapistId: therapistMode.value ? therapistId.value : undefined,
        appointTime: appointTimeFull.value,
        addressId: selectedAddress.value!.id,
        userRemark: userRemark.value || undefined,
        durationMinutes: selectedService.value!.durationMin,
      })
      const query = new URLSearchParams({ orderNo: res.orderNo, payDeadline: res.payDeadline })
      uni.redirectTo({ url: `/pages/order/pay?${query.toString()}` })
    }
    catch (e) {
      console.error('创建订单失败:', e)
      uni.showToast({ title: '下单失败，请重试', icon: 'none' })
    }
    finally {
      submitting.value = false
    }
  }

  /**
   * 入参解析与首屏取数。返回 abort / redirect 时页面负责跳转，其余情况数据已在途。
   */
  function prepare(options: Record<string, string | undefined>): IPrepareResult {
    const hasTherapist = !!options.therapistId
    if (!hasTherapist && !options.serviceId)
      return { abort: true }

    therapistMode.value = hasTherapist

    // 未登录 → 回跳必须带走全部入参：技师/服务/预约日期/时段。
    // 只留 therapistId 会让用户从技师详情点选的时段在登录后凭空丢失。
    if (!tokenStore.hasLogin && !allowGuest()) {
      const params = new URLSearchParams()
      for (const key of ['therapistId', 'serviceId', 'appointDate', 'appointTime'] as const) {
        const val = options[key]
        if (val)
          params.set(key, String(val))
      }
      const redirect = encodeURIComponent(`/pages/order/create?${params.toString()}`)
      return { redirect: `/pages/login/index?redirect=${redirect}` }
    }

    therapistId.value = options.therapistId ?? ''
    if (options.serviceId)
      selectedServiceId.value = options.serviceId
    activeDate.value = options.appointDate || formatDate(new Date())
    days.value = buildScheduleDays()

    if (hasTherapist) {
      loadDetail()
      loadServices()
    }
    else {
      loadPlatformServices()
    }
    loadAddresses()

    if (options.appointTime) {
      const preTime = options.appointTime
      const unwatch = watch(schedule, (val) => {
        if (val?.slots) {
          const match = val.slots.find(s => s.start === preTime && s.available === 1)
          if (match)
            selectedSlot.value = match
          // 数据到达即收口：无匹配也停止监听，避免 watcher 长期残留
          unwatch()
        }
      })
    }

    return {}
  }

  return {
    // 状态
    therapistMode,
    detail,
    services,
    selectedServiceId,
    userRemark,
    schedule,
    days,
    activeDate,
    selectedSlot,
    scheduleLoading,
    calcLoading,
    agreed,
    toastRef,
    // 派生
    remarkCount,
    canSubmit,
    serviceCover,
    serviceInfo,
    contactInfo,
    timeInfo,
    costItems,
    payAmount,
    slots,
    // 动作
    say,
    handlePick,
    handleToggleAgree,
    handleSubmit,
    prepare,
  }
}

// ============ 工具函数 ============
function addressText(addr: IUserAddress): string {
  return `${addr.city}${addr.district || ''}${addr.street || ''}${addr.address}`
}

function formatDate(d: Date): string {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

function weekdayLabel(d: Date): string {
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[d.getDay()]
}
