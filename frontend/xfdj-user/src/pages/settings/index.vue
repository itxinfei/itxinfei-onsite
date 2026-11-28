<script lang="ts" setup>
import { ref } from 'vue'
import type { IProfileEditReq } from '@/api/privacy'
import {
  accountDeactivate,
  CONSENT_TYPE_MAP,
  consentRevoke,
  dataExport,
  DELETE_SCOPE_MAP,
  deleteData,
  getDataSummary,
  profileEditRequest,
} from '@/api/privacy'
import { errorMessage } from '@/utils/error'
import { useTokenStore } from '@/stores/token'
import EditRequestForm from './_components/edit-request-form.vue'

defineOptions({ name: 'SettingsPage' })

definePage({
  style: {
    navigationBarTitleText: '设置',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端设置
 * 1:1 复刻 docs/prototypes/c-settings.html（结构 / 文案 / 素材）
 * 样式来源：c-settings.html <style>（仅 body 底色）+ app.css 共享类
 * PIPL 六权利（08 §2.9 / 30 §9.7.5）：原型含导出/撤回/注销三行，
 * 本批按 30 §9.7.5 补「查阅/删除/更正」三行并全部接真接口。
 * ============================================================ */

const tokenStore = useTokenStore()
const toastRef = ref<{ show: (text: string) => void } | null>(null)
const cacheSizeText = ref('未统计')
const KEEP_STORAGE_KEYS = new Set(['token', 'user', 'accessTokenExpireTime', 'refreshTokenExpireTime'])

function say(msg: string) {
  toastRef.value?.show(msg)
}

/** PIPL 操作前置：未登录直接提示，不产生假成功 */
function requireLogin(): boolean {
  if (tokenStore.hasLogin)
    return true
  say('请先登录后再操作')
  return false
}

/** 授权类型 → 响应字段（08 §2.9 ConsentStatusResp） */
const CONSENT_FIELD: Record<number, 'marketing' | 'profile' | 'location'> = {
  1: 'marketing',
  2: 'profile',
  3: 'location',
}

/** 可携权：异步导出全量数据包（ZIP 链接推消息中心 · 24h 有效 · 7 天/次） */
async function handleExport() {
  if (!requireLogin())
    return
  try {
    const resp = await dataExport()
    say(`导出申请已提交（单号 ${resp.requestId}），链接将推送至消息中心`)
  }
  catch (e) {
    console.error('提交数据导出失败:', e)
    say(errorMessage(e, '导出申请失败，请稍后重试'))
  }
}

/** 查阅权：脱敏实名/手机 + 各类数据计数 */
async function handleSummary() {
  if (!requireLogin())
    return
  try {
    const s = await getDataSummary()
    uni.showModal({
      title: '个人信息摘要',
      content: `实名：${s.realName}\n手机：${s.mobile}\n地址：${s.addressCount} 条\n订单：${s.orderCount} 条\n浏览记录：${s.footprintCount} 条\nIM 会话：${s.imSessionCount} 个`,
      showCancel: false,
      confirmText: '知道了',
    })
  }
  catch (e) {
    console.error('查询个人信息摘要失败:', e)
    say(errorMessage(e, '查询失败，请稍后重试'))
  }
}

/** 删除权：先选范围（1 浏览 / 2 地址 / 3 IM），二次确认后调 DELETE（30 天软删） */
function handleDeleteData() {
  if (!requireLogin())
    return
  const labels = Object.values(DELETE_SCOPE_MAP)
  uni.showActionSheet({
    itemList: labels,
    success: (res) => {
      const scope = Number(Object.keys(DELETE_SCOPE_MAP)[res.tapIndex])
      confirmDelete(scope)
    },
  })
}

function confirmDelete(scope: number) {
  uni.showModal({
    title: '删除个人数据',
    content: `确认删除「${DELETE_SCOPE_MAP[scope]}」？删除后 30 天内可恢复，已进行订单依法保留。`,
    success: async (res) => {
      if (!res.confirm)
        return
      try {
        const resp = await deleteData([scope])
        say(`已受理删除（单号 ${resp.requestId}）`)
      }
      catch (e) {
        console.error('删除个人数据失败:', e)
        say(errorMessage(e, '删除失败，请稍后重试'))
      }
    },
  })
}

/** 更正权：页内表单子组件提交（写 audit_queue 人工审核 3 工作日） */
const formRef = ref<{ submit: () => void } | null>(null)
const editing = ref(false)
const submitting = ref(false)

function openEditForm() {
  if (!requireLogin())
    return
  editing.value = true
}

function closeForm() {
  submitting.value = false
  editing.value = false
}

function handleInvalid(msg: string) {
  say(msg)
}

async function handleEditSubmit(payload: IProfileEditReq) {
  if (submitting.value)
    return
  submitting.value = true
  try {
    const resp = await profileEditRequest(payload)
    editing.value = false
    say(`更正申请已受理（单号 ${resp.requestId}），3 个工作日内处置`)
  }
  catch (e) {
    console.error('提交资料更正失败:', e)
    say(errorMessage(e, '提交失败，请稍后重试'))
  }
  finally {
    submitting.value = false
  }
}

/** 撤回同意权：三项授权一次撤回，即时生效 */
function handleRevokeConsent() {
  if (!requireLogin())
    return
  uni.showModal({
    title: '撤回授权同意',
    content: '确认撤回营销推送、画像分析、位置采集三项授权？撤回后部分功能不可用，不影响基础服务。',
    success: async (res) => {
      if (!res.confirm)
        return
      try {
        const st = await consentRevoke([1, 2, 3])
        const off = Object.keys(CONSENT_TYPE_MAP)
          .map(k => Number(k))
          .filter(t => st[CONSENT_FIELD[t]] === 0)
          .map(t => CONSENT_TYPE_MAP[t])
          .join('、')
        say(off ? `已撤回：${off}` : '授权状态已更新')
      }
      catch (e) {
        console.error('撤回授权失败:', e)
        say(errorMessage(e, '撤回失败，请稍后重试'))
      }
    },
  })
}

/** 注销权：二次确认 → 14 天冷静期（期内登录即恢复） */
function handleDeactivate() {
  if (!requireLogin())
    return
  uni.showModal({
    title: '注销账号',
    content: '注销后进入 14 天冷静期，期内登录即恢复；期满后 30 天内平台将全量删除或匿名化您的个人信息，操作不可恢复。',
    confirmText: '确认注销',
    success: async (res) => {
      if (!res.confirm)
        return
      try {
        const resp = await accountDeactivate()
        say(`注销申请已受理，冷静期至 ${resp.coolingDeadline}，期内登录即恢复`)
      }
      catch (e) {
        console.error('注销账号失败:', e)
        say(errorMessage(e, '注销失败，请稍后重试'))
      }
    },
  })
}

// data-page 目标页 → 已存在 src/pages/ 的路由；其余按原型占位提示
const PAGE_MAP: Record<string, string> = {
  'c-realname.html': '/pages/realname/index',
}

function handleClearCache() {
  const info = uni.getStorageInfoSync()
  const cacheKeys = info.keys.filter(key => !KEEP_STORAGE_KEYS.has(key))
  cacheKeys.forEach(key => uni.removeStorageSync(key))
  const remaining = uni.getStorageInfoSync()
  cacheSizeText.value = remaining.currentSize > 0 ? `${remaining.currentSize} KB` : '0 KB'
  say('本地缓存已清理，登录状态已保留')
}

function go(page: string) {
  const url = PAGE_MAP[page]
  if (url) {
    uni.navigateTo({ url })
    return
  }
  say('页面开发中')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">设置</text>
    <app-page-head title="设置" />

    <view v-if="!editing" class="page-body" aria-label="设置项">
      <text class="sec-title">账号与安全</text>
      <view class="list-group" aria-label="账号与安全设置">
        <view class="list-row" hover-class="press-hover" :hover-stay-time="80" @tap="say('更换手机号需原手机号验证（即将开放）')">
          <text class="list-row__label">手机号</text>
          <text class="list-row__value num">138****0000</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" data-page="c-realname.html" hover-class="press-hover" :hover-stay-time="80" @tap="go('c-realname.html')">
          <text class="list-row__label">实名认证</text>
          <text class="list-row__value">已认证</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" hover-class="press-hover" :hover-stay-time="80" @tap="say('微信已绑定，可用于快捷登录')">
          <text class="list-row__label">微信绑定</text>
          <text class="list-row__value">已绑定</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" hover-class="press-hover" :hover-stay-time="80" @tap="say('设置登录密码（即将开放）')">
          <text class="list-row__label">登录密码</text>
          <text class="list-row__value">未设置</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="sec-title">通知与通用</text>
      <view class="list-group" aria-label="通知与通用设置">
        <view class="list-row" hover-class="press-hover" :hover-stay-time="80" @tap="say('消息通知已开启（订阅消息通道）')">
          <text class="list-row__label">消息通知</text>
          <text class="list-row__value">已开启</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleClearCache" @keydown.enter="handleClearCache" @keyup.space="handleClearCache">
          <text class="list-row__label">清除缓存</text>
          <text class="list-row__value num">{{ cacheSizeText }}</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" hover-class="press-hover" :hover-stay-time="80" @tap="say('心飞到家 v1.0.0')">
          <text class="list-row__label">关于我们</text>
          <text class="list-row__value">v1.0.0</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="sec-title">隐私与数据</text>
      <view class="list-group" aria-label="隐私与数据设置">
        <view class="list-row" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleExport" @keydown.enter="handleExport" @keyup.space="handleExport">
          <text class="list-row__label">个人信息副本</text>
          <text class="list-row__value">导出</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleSummary" @keydown.enter="handleSummary" @keyup.space="handleSummary">
          <text class="list-row__label">查阅个人信息摘要</text>
          <text class="list-row__value">查阅</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleDeleteData" @keydown.enter="handleDeleteData" @keyup.space="handleDeleteData">
          <text class="list-row__label">删除指定范围数据</text>
          <text class="list-row__value">浏览 / 地址 / IM</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="openEditForm" @keydown.enter="openEditForm" @keyup.space="openEditForm">
          <text class="list-row__label">资料更正申请</text>
          <text class="list-row__value">人工审核</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleRevokeConsent" @keydown.enter="handleRevokeConsent" @keyup.space="handleRevokeConsent">
          <text class="list-row__label">撤回授权同意</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row list-row--alert" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="handleDeactivate" @keydown.enter="handleDeactivate" @keyup.space="handleDeactivate">
          <text class="list-row__label">注销账号</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="xs muted center">心飞到家 v1.0.0</text>
    </view>

    <!-- 资料更正申请（08 §2.9 更正权，页内表单视图） -->
    <template v-if="editing">
      <EditRequestForm
        ref="formRef"
        :visible="editing"
        @close="closeForm"
        @submit="handleEditSubmit"
        @invalid="handleInvalid"
      />

      <view class="submit-bar">
        <view class="btn btn--quiet" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="closeForm" @keydown.enter="closeForm" @keyup.space="closeForm">
          <text>取消</text>
        </view>
        <view class="btn btn--primary" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="formRef?.submit()" @keydown.enter="formRef?.submit()" @keyup.space="formRef?.submit()">
          <text>{{ submitting ? '提交中…' : '提交申请' }}</text>
        </view>
      </view>
    </template>

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：设置内容加载即一次轻升（仅一次）。
 * 点按反馈：设置行按下微缩 + 底色过渡，过渡走令牌。 */
@keyframes st-rise {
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
  animation: st-rise var(--dur-long) var(--ease-out) both;
}

.list-row {
  transition:
    background-color var(--dur-micro) var(--ease-out),
    transform var(--dur-micro) var(--ease-out);

  &:active {
    background-color: var(--color-paper-2);
    transform: scale(0.99);
  }
}
</style>
