<script lang="ts" setup>
definePage({
  style: {
    // 二级说明页保留原生导航栏（需要系统返回入口），与 globalStyle 的自绘页头区分
    navigationStyle: 'default',
    navigationBarTitleText: '关于',
  },
})
</script>

<template>
  <view class="mt-10 text-center text-green-500">
    关于页面
  </view>
</template>
