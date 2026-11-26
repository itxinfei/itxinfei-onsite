/** 商户列表数据口径（页面与商户卡组件共用；`<script setup>` 内不能 export，故单列本文件）。 */
export interface ITag {
  label: string
  cls: string
}

export interface IMerchant {
  id: string
  name: string
  avatar: string
  badge: string
  tags: ITag[]
  eta: string
  score?: string
  shop: string
  orders: string
  serve: string
  fee: string
  fav: string
  msg: string
}
