<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { deleteAddress, getAddressList, setDefaultAddress, type IUserAddress } from '@/api/address'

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

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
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

/** 示例地址（接口无数据时回退，保持原型观感） */
const fallback: Address[] = [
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

/** 真实地址（08 §2.9） */
const remote = ref<Address[]>([])
const usingRemote = ref(false)

/** 手机号脱敏（19 §6 个人信息保护：列表不展示完整号码） */
function maskMobile(mobile: string): string {
  return mobile.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

function toAddress(a: IUserAddress): Address {
  const region = [a.province, a.city, a.district, a.street].filter(Boolean).join('')
  return {
    id: Number(a.id),
    name: a.name,
    phone: maskMobile(a.mobile || ''),
    tag: a.isDefault === 1 ? '默认' : undefined,
    detail: a.address ? `${region} · ${a.address}` : region,
    isDefault: a.isDefault === 1,
    tipSetDefault: '设为默认地址（set-default）',
  }
}

const source = computed(() => (usingRemote.value ? remote.value : fallback))

async function loadAddresses() {
  try {
    const list = await getAddressList()
    if (list?.length) {
      remote.value = list.map(toAddress)
      usingRemote.value = true
    }
  }
  catch (e) {
    console.error('加载收货地址失败:', e)
  }
}

onLoad(loadAddresses)

async function handleSetDefault(addr: Address) {
  if (!usingRemote.value) {
    say(addr.tipSetDefault)
    return
  }
  try {
    await setDefaultAddress(String(addr.id))
    await loadAddresses()
    say('已设为默认地址')
  }
  catch (e) {
    console.error('设为默认地址失败:', e)
  }
}

async function handleDelete(addr: Address) {
  if (!usingRemote.value) {
    say('删除前需二次确认')
    return
  }
  try {
    await uni.showModal({ title: '删除地址', content: `确认删除「${addr.name}」的地址？` })
  }
  catch {
    return
  }
  try {
    await deleteAddress(String(addr.id))
    await loadAddresses()
    say('已删除')
  }
  catch (e) {
    console.error('删除地址失败:', e)
  }
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">收货地址</text>
    <app-page-head title="收货地址" back-label="" @back="say('返回上一页')">
      <template #right>
        <view class="head-action" @tap="say('新增地址（单用户上限 20 条）')">
          <image class="icon" src="/static/proto/icons/i-plus-ink2.svg" mode="aspectFit" />
          <text>新增</text>
        </view>
      </template>
    </app-page-head>

    <view class="page-body" aria-label="收货地址列表">
      <text class="sec-title">常用地址</text>

      <view
        v-for="addr in source"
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
          <view class="btn btn--sm btn--quiet" @tap="handleSetDefault(addr)">
            <text>设为默认</text>
          </view>
          <view class="btn btn--sm btn--quiet" @tap="say('编辑该地址（user/address/{id}）')">
            <text>编辑</text>
          </view>
          <view class="btn btn--sm btn--danger" @tap="handleDelete(addr)">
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

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：地址列表加载即一次轻升（仅一次）。
 * 点按反馈：地址行、按钮、顶栏操作按下微缩，过渡走令牌。 */
@keyframes ad-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-body {
  animation: ad-rise var(--dur-long) var(--ease-out) both;
}

.list-row,
.btn,
.head-action {
  transition: transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.97);
  }
}

.list-row:active {
  background-color: var(--color-paper-2);
}

.btn--primary:active {
  box-shadow: 0 2px 6px -2px oklch(55% 0.16 155 / 0.5);
}
</style>
