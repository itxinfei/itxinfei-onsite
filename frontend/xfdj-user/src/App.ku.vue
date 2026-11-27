<script setup lang="ts">
import { ref } from 'vue'

/**
 * App 级全局容器（unibest 约定：KuRootView 承载页面渲染）。
 *
 * tabbar 不在这里渲染：H5 下同一页面内 App.ku 会被创建多份（实测 8 份），
 * 在 App.ku 里渲染 tabbar 会得到 8 份叠影；Teleport 到 body 则更糟——
 * 节点在实例销毁时残留，实测 body 里堆到 8~17 份 .tabbar，还多出约 72px 空白，
 * 并在非 tab 页触发 uni.hideTabBar 报 "not TabBar page"。
 * 因此 tabbar 由 5 个 tab 页各自渲染一份（fixed 定位，不占流）。
 */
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
  </view>
</template>
