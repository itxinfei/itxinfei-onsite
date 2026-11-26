/**
 * 订单详情页子组件共享类型。
 * handler 由页面注入（组件只负责渲染与点击转发），避免组件反向依赖业务 API。
 */
export interface IActionBtn {
  key: string
  label: string
  cls: string
  handler: () => void
}
