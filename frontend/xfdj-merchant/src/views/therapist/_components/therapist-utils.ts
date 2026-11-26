/**
 * 技师管理共用口径（列表表格 / 右侧详情 / 审核弹窗三处共用）。
 *
 * - STATUS_CHIPS：筛选 chips，与原型 m-technician.html 一致（全部/待审核/在线/休息/离线）
 * - matchChip：列表筛选与 chips 同一口径，避免「筛了却看不到」的自相矛盾
 * - statusOf：列表「状态」列文案 + 圆点色（原型用 dot 而非标签）
 * - levelTagClass：等级标签色（高级/中级用 brand，初级用中性）
 * - statusTagType / onlineTagType：详情卡与审核弹窗里的 el-tag 色
 *
 * 返回类型由分支字面量推导，el-tag 的 type 与模板补丁都能通过类型检查。
 */
export type ChipKey = '' | 'pending' | 'online' | 'rest' | 'offline'

export const STATUS_CHIPS = [
  { label: '全部', value: '' },
  { label: '待审核', value: 'pending' },
  { label: '在线', value: 'online' },
  { label: '休息', value: 'rest' },
  { label: '离线', value: 'offline' },
] as const satisfies readonly { label: string, value: ChipKey }[]

type TherapistLike = { status: number, onlineStatus: number }

/** 「待审核」优先于在线状态：待审核技师即使在线也先走审核流程。 */
export function isPending(row: TherapistLike) {
  return row.status === 0
}

export function isOnline(row: TherapistLike) {
  return row.onlineStatus === 1 || row.onlineStatus === 2
}

export function isRest(row: TherapistLike) {
  return row.status === 2 || row.onlineStatus === 3
}

export function isOffline(row: TherapistLike) {
  return row.onlineStatus === 0
}

/** chips 筛选的唯一口径（页面筛选与列表状态列共用）。 */
export function matchChip(row: TherapistLike, chip: ChipKey) {
  switch (chip) {
    case 'pending':
      return isPending(row)
    case 'online':
      return !isPending(row) && isOnline(row)
    case 'rest':
      return !isPending(row) && isRest(row)
    case 'offline':
      return !isPending(row) && isOffline(row)
    default:
      return true
  }
}

/** 状态列：文案 + 圆点修饰类（空串=默认灰点，对应原型待审核）。 */
export function statusOf(row: TherapistLike) {
  if (isPending(row))
    return { label: '待审核', dot: '' }
  if (row.status === 2)
    return { label: '休息', dot: 'is-rest' }
  if (row.onlineStatus === 2)
    return { label: '服务中', dot: 'is-on' }
  if (row.onlineStatus === 1)
    return { label: '在线', dot: 'is-on' }
  if (row.onlineStatus === 3)
    return { label: '休息', dot: 'is-rest' }
  return { label: '离线', dot: 'is-off' }
}

export function levelTagClass(level: number) {
  if (level === 3 || level === 4)
    return 'tag tag--brand'
  return 'tag'
}

export function statusTagType(status: number) {
  if (status === 1)
    return 'success'
  if (status === 0)
    return 'warning'
  if (status === 4)
    return 'danger'
  return 'info'
}

export function onlineTagType(online: number) {
  if (online === 1)
    return 'success'
  if (online === 2)
    return 'primary'
  if (online === 3)
    return 'warning'
  return 'info'
}
