<script lang="ts" setup>
import { ref } from 'vue'

defineOptions({ name: 'AddressPage' })

definePage({
  style: {
    navigationBarTitleText: '收货地址',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端收货地址
 * 1:1 复刻 docs/prototypes/c-address.html（结构 / 文案 / 素材）
 * 样式来源：c-address.html <style>（仅 body 底色）+ app.css 共享类
 * 图标：原型 #i-45（加号）在 /static/proto/icons 无同名文件，按语义最近取 i-plus-ink2.svg
 * ============================================================ */

const toast = ref({ visible: false, text: '' })
let timer: ReturnType<typeof setTimeout> | undefined

function say(msg: string) {
  toast.value = { visible: true, text: msg }
  if (timer)
    clearTimeout(timer)
  timer = setTimeout(() => {
    toast.value.visible = false
  }, 1900)
}

interface Address {
  id: number
  name: string
  phone: string
  tag?: string
  detail: string
  isDefault: boolean
  tipSetDefault: string
}

const addresses: Address[] = [
  {
    id: 1,
    name: '王先生',
    phone: '138****0000',
    tag: '默认',
    detail: '武汉市江汉区青年路 88 号 · 3 栋 16-2',
    isDefault: true,
    tipSetDefault: '当前已是默认地址，无需再设',
  },
  {
    id: 2,
    name: '李女士',
    phone: '139****8888',
    detail: '武汉市武昌区中南路 12 号 · 万商大厦 A 座 2201',
    isDefault: false,
    tipSetDefault: '设为默认地址（set-default）',
  },
  {
    id: 3,
    name: '王先生',
    phone: '138****0000',
    tag: '公司',
    detail: '武汉市洪山区光谷大道 77 号 · 国际企业中心 5 号楼 9 层',
    isDefault: false,
    tipSetDefault: '设为默认地址（set-default）',
  },
]
</script>

<template>
  <view class="app">
    <text class="visually-hidden">收货地址</text>
    <view class="page-head">
      <view class="head-row">
        <view class="head-back" @tap="say('返回上一页')">
          <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
        </view>
        <text class="head-title">收货地址</text>
        <view class="head-action" @tap="say('新增地址（单用户上限 20 条）')">
          <image class="icon" src="/static/proto/icons/i-plus-ink2.svg" mode="aspectFit" />
          <text>新增</text>
        </view>
      </view>
    </view>

    <view class="page-body" aria-label="收货地址列表">
      <text class="sec-title">常用地址</text>

      <view
        v-for="addr in addresses"
        :key="addr.id"
        class="card stack stack--xs"
      >
        <view class="row row--sm">
          <text class="strong">{{ addr.name }}</text>
          <text class="small muted num">{{ addr.phone }}</text>
          <text v-if="addr.tag" class="tag" :class="{ 'tag--brand': addr.isDefault }">{{ addr.tag }}</text>
        </view>
        <view class="small">{{ addr.detail }}</view>
        <view class="rule" />
        <view class="row row--sm">
          <view class="btn btn--sm btn--quiet" @tap="say(addr.tipSetDefault)">
            <text>设为默认</text>
          </view>
          <view class="btn btn--sm btn--quiet" @tap="say('编辑该地址（user/address/{id}）')">
            <text>编辑</text>
          </view>
          <view class="btn btn--sm btn--danger" @tap="say(addr.isDefault ? '删除前需二次确认；默认地址不可直接删除' : '删除前需二次确认')">
            <text>删除</text>
          </view>
        </view>
      </view>

      <text class="xs muted">上门地址需精确到门牌号；超出服务范围时下单会提示不可预约（08 §2.2）。</text>
    </view>

    <view class="submit-bar">
      <view class="btn btn--primary" @tap="say('新增收货地址（user/address/create）')">
        <text>新增收货地址</text>
      </view>
    </view>

    <view class="toast" :class="{ 'is-on': toast.visible }">
      {{ toast.text }}
    </view>
  </view>
</template>
