<script lang="ts" setup>
/**
 * 心飞到家 · C 端收货地址
 * 1:1 复刻 docs/prototypes/c-address.html（结构 / 文案 / 素材）
 * 数据：08 §2.9 地址簿 CRUD（2026-11-21 接线，真实数据替换原型示例数据）
 * 新增 / 编辑为页内表单视图（无独立原型页，复用共享 .form-row / .input）
 */
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import {
  createAddress,
  deleteAddress,
  getAddressList,

  setDefaultAddress,
  updateAddress,
} from '@/api/address'
import type { IAddressCreateReq, IUserAddress } from '@/api/address'

defineOptions({ name: 'AddressPage' })

definePage({
  style: {
    navigationBarTitleText: '收货地址',
    navigationStyle: 'custom',
  },
})

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

interface Address {
  id: number
  name: string
  phone: string
  detail: string
  isDefault: boolean
}

/** 地址簿原始数据（08 §2.9 UserAddressResp） */
const rows = ref<IUserAddress[]>([])
const usingRemote = computed(() => rows.value.length > 0)

/** 手机号脱敏（19 §6 个人信息保护：列表不展示完整号码） */
function maskMobile(mobile: string): string {
  return mobile.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const source = computed<Address[]>(() =>
  rows.value.map((a) => {
    const region = [a.province, a.city, a.district, a.street].filter(Boolean).join('')
    return {
      id: Number(a.id),
      name: a.name,
      phone: maskMobile(a.mobile || ''),
      detail: a.address ? `${region} · ${a.address}` : region,
      isDefault: a.isDefault === 1,
    }
  }),
)

async function loadAddresses() {
  try {
    rows.value = (await getAddressList()) ?? []
  }
  catch (e) {
    console.error('加载收货地址失败:', e)
  }
}

onLoad(loadAddresses)

/* ============ 新增 / 编辑（页内表单，08 §2.9 create / update） ============ */
const EMPTY_FORM: IAddressCreateReq = {
  name: '',
  mobile: '',
  province: '',
  city: '',
  district: '',
  street: '',
  address: '',
  isDefault: false,
}

const editing = ref(false)
const editingId = ref('')
const submitting = ref(false)
const form = ref<IAddressCreateReq>({ ...EMPTY_FORM })

function openCreate() {
  editingId.value = ''
  // 首个地址默认设为默认地址
  form.value = { ...EMPTY_FORM, isDefault: !usingRemote.value }
  editing.value = true
}

function openEdit(addr: Address) {
  const raw = rows.value.find(r => String(r.id) === String(addr.id))
  if (!raw)
    return
  editingId.value = String(raw.id)
  form.value = {
    name: raw.name,
    mobile: raw.mobile,
    province: raw.province || '',
    city: raw.city || '',
    district: raw.district || '',
    street: raw.street || '',
    address: raw.address || '',
    isDefault: raw.isDefault === 1,
  }
  editing.value = true
}

function closeForm() {
  editing.value = false
}

async function submitForm() {
  const f = form.value
  if (!f.name.trim()) {
    say('请填写联系人')
    return
  }
  if (!/^1\d{10}$/.test(f.mobile.trim())) {
    say('请填写正确的手机号')
    return
  }
  if (!f.city.trim()) {
    say('请填写城市')
    return
  }
  if (!f.address.trim()) {
    say('请填写详细地址')
    return
  }
  submitting.value = true
  try {
    if (editingId.value) {
      await updateAddress(editingId.value, { ...f })
      say('地址已更新')
    }
    else {
      await createAddress({ ...f })
      say('地址已新增')
    }
    editing.value = false
    await loadAddresses()
  }
  catch (e) {
    console.error('保存地址失败:', e)
  }
  finally {
    submitting.value = false
  }
}

/** 默认地址开关（uni switch change：e.detail.value） */
function onDefaultChange(e: { detail: { value: boolean } }) {
  form.value.isDefault = e.detail.value
}

async function handleSetDefault(addr: Address) {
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
    <app-page-head :title="editing ? (editingId ? '编辑地址' : '新增地址') : '收货地址'">
      <template #right>
        <view v-if="!editing" class="head-action" @tap="openCreate">
          <image class="icon" src="/static/proto/icons/i-plus-ink2.svg" mode="aspectFit" />
          <text>新增</text>
        </view>
      </template>
    </app-page-head>

    <!-- 地址列表 -->
    <view v-if="!editing" class="page-body" aria-label="收货地址列表">
      <text class="sec-title">常用地址</text>

      <view
        v-for="addr in source"
        :key="addr.id"
        class="card stack stack--xs"
      >
        <view class="row row--sm">
          <text class="strong">{{ addr.name }}</text>
          <text class="small muted num">{{ addr.phone }}</text>
          <text v-if="addr.isDefault" class="tag tag--brand">默认</text>
        </view>
        <view class="small">
          {{ addr.detail }}
        </view>
        <view class="rule" />
        <view class="row row--sm">
          <view class="btn btn--sm btn--quiet" @tap="handleSetDefault(addr)">
            <text>设为默认</text>
          </view>
          <view class="btn btn--sm btn--quiet" @tap="openEdit(addr)">
            <text>编辑</text>
          </view>
          <view class="btn btn--sm btn--danger" @tap="handleDelete(addr)">
            <text>删除</text>
          </view>
        </view>
      </view>

      <view v-if="!usingRemote" class="empty-state">
        <image class="icon" src="/static/proto/icons/i-empty-rule.svg" mode="aspectFit" />
        <view class="empty-state__text">
          <text>还没有收货地址</text>
          <text>新增一个地址，下单更便捷</text>
        </view>
      </view>

      <text class="xs muted">上门地址需精确到门牌号；超出服务范围时下单会提示不可预约（08 §2.2）。</text>
    </view>

    <!-- 新增 / 编辑表单 -->
    <view v-else class="page-body" aria-label="地址表单">
      <view class="form-row">
        <text class="form-row__label">联系人</text>
        <input v-model="form.name" class="input" placeholder="收货人姓名" aria-label="联系人">
      </view>
      <view class="form-row">
        <text class="form-row__label">手机号</text>
        <input v-model="form.mobile" class="input" type="tel" :maxlength="11" placeholder="联系手机号" aria-label="手机号">
      </view>
      <view class="form-row">
        <text class="form-row__label">省 / 市 / 区</text>
        <input v-model="form.province" class="input" placeholder="省（选填）" aria-label="省">
        <input v-model="form.city" class="input" placeholder="市（必填）" aria-label="市">
        <input v-model="form.district" class="input" placeholder="区（选填）" aria-label="区">
      </view>
      <view class="form-row">
        <text class="form-row__label">详细地址</text>
        <input v-model="form.street" class="input" placeholder="街道（选填）" aria-label="街道">
        <input v-model="form.address" class="input" placeholder="楼栋、门牌号（必填）" aria-label="详细地址">
      </view>
      <view class="row row--sm">
        <text class="form-row__label">设为默认地址</text>
        <switch :checked="form.isDefault" @change="onDefaultChange" />
      </view>
    </view>

    <view class="submit-bar">
      <template v-if="!editing">
        <view class="btn btn--primary" @tap="openCreate">
          <text>新增收货地址</text>
        </view>
      </template>
      <template v-else>
        <view class="btn btn--quiet" @tap="closeForm">
          <text>取消</text>
        </view>
        <view class="btn btn--primary" @tap="submitForm">
          <text>{{ submitting ? '保存中…' : '保存' }}</text>
        </view>
      </template>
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
  transition:
    transform var(--dur-micro) var(--ease-out),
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
  box-shadow: var(--shadow-btn-press);
}
</style>
