<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import FgTabbar from '@/tabbar/index.vue'
import { isPageTabbar } from './tabbar/store'
import { currRoute } from './utils'

// #ifdef H5
// H5 是 SPA：App 级 onShow 只在首屏触发一次，路由切换不会刷新，
// 导致详情/列表/搜索等非 tab 页一直挂着 tabbar（初始值 true）。
// 改为监听 hash 变化实时判断，与原生 tabbar 一致：只在 tab 页显示。

const h5RoutePath = ref('')

function syncRoutePathFromHash() {
  const hash = window.location.hash.replace(/^#/, '') || '/'
  h5RoutePath.value = hash.split('?')[0]
}

onMounted(() => {
  syncRoutePathFromHash()
  window.addEventListener('hashchange', syncRoutePathFromHash)
})

onUnmounted(() => {
  window.removeEventListener('hashchange', syncRoutePathFromHash)
})

// 变量名带 H5 后缀：vue-tsc 不做条件编译预处理，与非 H5 分支的 ref 同名会被判重复声明
const isCurrentPageTabbarH5 = computed(() => {
  const path = h5RoutePath.value
  if (!path || path === '/') {
    return true
  }
  return isPageTabbar(path)
})
// #endif

// #ifndef H5
const isCurrentPageTabbar = ref(true)
onShow(() => {
  const { path } = currRoute()
  // “蜡笔小开心”提到本地是 '/pages/index/index'，线上是 '/' 导致线上 tabbar 不见了
  // 所以这里需要判断一下，如果是 '/' 就当做首页，也要显示 tabbar
  if (path === '/') {
    isCurrentPageTabbar.value = true
  }
  else {
    isCurrentPageTabbar.value = isPageTabbar(path)
  }
})
// #endif

const helloKuRoot = ref('Hello AppKuVue')

const exposeRef = ref('this is form app.Ku.vue')

defineExpose({
  exposeRef,
})
</script>

<template>
  <view>
    <!-- 这个先隐藏了，知道这样用就行 -->
    <view class="hidden text-center">
      {{ helloKuRoot }}，这里可以配置全局的东西
    </view>

    <KuRootView />

    <!-- H5：uni-page 带 transform，会使内部 position:fixed 相对页面而非视口（滚动时 tabbar 跟走）。
         Teleport 到 body 后 fixed 相对视口，滚动保持固定。 -->
    <Teleport to="body">
      <!-- #ifdef H5 -->
      <FgTabbar v-if="isCurrentPageTabbarH5" />
      <!-- #endif -->
      <!-- #ifndef H5 -->
      <FgTabbar v-if="isCurrentPageTabbar" />
      <!-- #endif -->
    </Teleport>
  </view>
</template>
