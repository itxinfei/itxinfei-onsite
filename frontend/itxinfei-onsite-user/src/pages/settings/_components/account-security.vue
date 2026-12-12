<script lang="ts" setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { getUserInfo } from '@/api/login'
import type { IUserInfoRes } from '@/api/types/login'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'SettingsAccountSecurity' })

const tokenStore = useTokenStore()
const profile = ref<IUserInfoRes | null>(null)
const profileLoading = ref(tokenStore.hasLogin)
const profileError = ref(false)
let profileSequence = 0

const mobileText = computed(() => {
  if (!tokenStore.hasLogin)
    return '登录后查看'
  if (profileLoading.value)
    return '加载中…'
  if (profileError.value)
    return '加载失败'
  return profile.value?.mobile || '未提供'
})

const realNameText = computed(() => {
  if (!tokenStore.hasLogin)
    return '登录后查看'
  if (profileLoading.value)
    return '加载中…'
  if (profileError.value)
    return '加载失败'
  return profile.value?.realName?.trim() ? '已认证' : '未认证'
})

async function loadProfile() {
  const requestId = ++profileSequence
  if (!tokenStore.hasLogin) {
    profile.value = null
    profileLoading.value = false
    profileError.value = false
    return
  }
  profileLoading.value = true
  profileError.value = false
  try {
    const info = await getUserInfo()
    if (requestId !== profileSequence)
      return
    profile.value = info
  }
  catch (e) {
    if (requestId !== profileSequence)
      return
    console.error('加载账号资料失败:', e)
    profile.value = null
    profileError.value = true
  }
  finally {
    if (requestId === profileSequence)
      profileLoading.value = false
  }
}

function goMobile() {
  if (profileError.value) {
    void loadProfile()
    return
  }
  if (!tokenStore.hasLogin)
    uni.navigateTo({ url: '/pages/login/index' })
}

function goRealname() {
  if (profileError.value) {
    void loadProfile()
    return
  }
  uni.navigateTo({ url: '/pages/realname/index' })
}

function handleKeydown(event: KeyboardEvent, action: () => void) {
  if (event.key === 'Enter' && !event.repeat) {
    event.preventDefault()
    action()
  }
  else if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
  }
}

function handleKeyup(event: KeyboardEvent, action: () => void) {
  if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
    if (!event.repeat)
      action()
  }
}

onMounted(() => {
  void loadProfile()
})

onBeforeUnmount(() => {
  profileSequence++
})

defineExpose({ reload: loadProfile })
</script>

<template>
  <view class="list-group" aria-label="账号与安全设置">
    <view
      class="list-row"
      :role="!tokenStore.hasLogin || profileError ? 'button' : undefined"
      :tabindex="!tokenStore.hasLogin || profileError ? 0 : -1"
      :hover-class="!tokenStore.hasLogin || profileError ? 'press-hover' : 'none'"
      :hover-stay-time="80"
      @tap="goMobile"
      @keydown="handleKeydown($event, goMobile)"
      @keyup="handleKeyup($event, goMobile)"
    >
      <text class="list-row__label">手机号</text>
      <text class="list-row__value num">{{ mobileText }}</text>
      <image v-if="!tokenStore.hasLogin || profileError" class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
    </view>
    <view class="list-row" role="button" tabindex="0" hover-class="press-hover" :hover-stay-time="80" @tap="goRealname" @keydown="handleKeydown($event, goRealname)" @keyup="handleKeyup($event, goRealname)">
      <text class="list-row__label">实名认证</text>
      <text class="list-row__value">{{ realNameText }}</text>
      <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
    </view>
    <view class="list-row is-static">
      <text class="list-row__label">微信绑定</text>
      <text class="list-row__value">未接入</text>
    </view>
    <view class="list-row is-static">
      <text class="list-row__label">登录密码</text>
      <text class="list-row__value">未接入</text>
    </view>
  </view>
</template>
