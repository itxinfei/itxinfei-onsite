export interface Address {
  id: string
  name: string
  phone: string
  detail: string
  isDefault: boolean
  /** 原型示例标签（如「公司」）；真实接口无该字段，仅演示数据携带 */
  tag?: string
}

/** 原型示例地址 —— 逐条对应 docs/prototypes/c-address.html 的 3 张卡（56 §5-Q3 甲） */
export const DEMO_ADDRESSES: Address[] = [
  { id: '1', name: '王先生', phone: '138****0000', detail: '武汉市江汉区青年路 88 号 · 3 栋 16-2', isDefault: true },
  { id: '2', name: '李女士', phone: '139****8888', detail: '武汉市武昌区中南路 12 号 · 万商大厦 A 座 2201', isDefault: false },
  { id: '3', name: '王先生', phone: '138****0000', detail: '武汉市洪山区光谷大道 77 号 · 国际企业中心 5 号楼 9 层', isDefault: false, tag: '公司' },
]

/** 手机号脱敏（19 §6 个人信息保护：列表不展示完整号码） */
export function maskMobile(mobile: string): string {
  return mobile.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}
