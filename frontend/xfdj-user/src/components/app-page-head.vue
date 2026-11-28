<script lang="ts" setup>
// 页头：口径唯一来源 docs/prototypes/app.css（.page-head / .page-head--bar / .head-row /
// .head-back / .head-title / .head-sub）。全站 23 页复用，页面只提供标题与右侧操作。
// 两种结构：row（默认，head-row 包裹，内容行）与 bar（横向栏，无 head-row，可带副标题）。
import { computed, getCurrentInstance } from 'vue'
import { HOME_PAGE } from '@/utils'

defineOptions({ name: 'AppPageHead' })

const props = withDefaults(
  defineProps<{
    /** 页面主标题；仅返回式浮层页头可留空 */
    title?: string
    /** bar 型副标题（商户动态 / 全部项目 / 用户评价） */
    sub?: string
    /** row = 内容行（默认）；bar = 横向栏 */
    mode?: 'row' | 'bar'
    /** 额外修饰类，如 page-head--tall / page-head--float */
    modifier?: string
    /** 是否显示返回钮（默认显示） */
    back?: boolean
    /** 返回钮无障碍文案（空则不输出 aria-label） */
    backLabel?: string
  }>(),
  { title: '', sub: '', mode: 'row', modifier: '', back: true, backLabel: '返回上一页' },
)

const emit = defineEmits<{ back: [] }>()
const instance = getCurrentInstance()

/**
 * 返回钮统一入口：父级传了 @back 自定义监听则完全交父级处理；
 * 未传时组件默认返回上一页，栈空（分享/直链进入）回首页，避免出现只弹 toast 的假返回。
 */
function handleBack() {
  if (instance?.vnode.props?.onBack) {
    emit('back')
    return
  }
  const pages = getCurrentPages()
  if (pages.length > 1) {
    uni.navigateBack()
  }
  else {
    uni.switchTab({
      url: HOME_PAGE,
      fail: () => uni.reLaunch({ url: HOME_PAGE }),
    })
  }
}

const headClass = computed(() => {
  const list = ['page-head']
  if (props.mode === 'bar') {
    list.push('page-head--bar')
  }
  if (props.modifier) {
    list.push(props.modifier)
  }
  return list.join(' ')
})
</script>

<template>
  <header :class="headClass">
    <view v-if="mode === 'row'" class="head-row">
      <view v-if="back" class="head-back" role="button" tabindex="0" :aria-label="backLabel || undefined" hover-class="press-hover" :hover-stay-time="80" @tap="handleBack" @keydown.enter="handleBack" @keyup.space="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <text v-if="title" class="head-title">{{ title }}</text>
      <slot name="right" />
    </view>
    <template v-else>
      <view v-if="back" class="head-back" role="button" tabindex="0" :aria-label="backLabel || undefined" hover-class="press-hover" :hover-stay-time="80" @tap="handleBack" @keydown.enter="handleBack" @keyup.space="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <text v-if="title" class="head-title">{{ title }}</text>
      <text v-if="sub" class="head-sub">{{ sub }}</text>
      <slot name="right" />
    </template>
  </header>
</template>
