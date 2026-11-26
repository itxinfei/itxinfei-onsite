<script lang="ts" setup>
/**
 * 商户详情 · 门店封面大图（原型 c-merchant-detail.html `.shop-cover`）。
 *
 * props: date —— 封面左下角上传时间
 * emits: back（返回）、feed（商户动态 ›）、coverH（封面实测高度，页面据此算吸顶阈值；
 *        小程序侧节点查询要 `.in(this)` 才取得到子组件内部节点）
 * 依赖：共享 `.head-back--hero` / `.icon`；吸顶导航由页面持有（粘性范围要挂在页面根上，
 *      放进本组件父级只剩「封面」这一小盒，sticky 会跟着跑出屏幕）。
 */
import { getCurrentInstance, nextTick, onMounted } from 'vue'

defineOptions({ name: 'ShopCover' })

defineProps<{ date: string }>()
const emit = defineEmits<{ back: [], feed: [], coverH: [height: number] }>()

onMounted(() => {
  nextTick(() => {
    const inst = getCurrentInstance()
    uni.createSelectorQuery()
      .in(inst?.proxy as any)
      .select('.shop-cover')
      .boundingClientRect((rect) => {
        const node = Array.isArray(rect) ? rect[0] : rect
        if (node && node.height)
          emit('coverH', node.height)
      })
      .exec()
  })
})
</script>

<template>
  <header class="shop-cover">
    <image class="hero__img" src="/static/proto/hero/detail-hero.jpg" mode="aspectFill" />
    <view class="head-back head-back--hero" hover-class="press-hover" :hover-stay-time="80" @tap="emit('back')">
      <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
    </view>
    <text class="hero__date">{{ date }}</text>
    <view class="hero__feed" hover-class="press-hover" :hover-stay-time="80" @tap="emit('feed')">
      商户动态 ›
    </view>
  </header>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchant-detail.html <style>；`.head-back--hero` 走共享层 */
.shop-cover {
  position: relative;
  height: var(--geo-shop-cover);
  overflow: hidden;
  background: var(--color-hero-bg);
}

.hero__img {
  position: absolute;
  right: 0;
  bottom: 0;
  display: block;
  width: auto;
  max-width: 62%;
  height: 100%;
  aspect-ratio: 768 / 960;
}

.hero__date {
  position: absolute;
  bottom: var(--space-3xl);
  left: var(--space-md);
  padding: 5px var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-ink-inverse);
  background: oklch(30% 0.02 60 / 0.5);
  border-radius: var(--radius-pill);
}

.hero__feed {
  position: absolute;
  right: var(--space-md);
  bottom: var(--space-3xl);
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
  padding: 7px 14px;
  font-family: inherit;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
  background: var(--color-paper);
  border: 0;
  border-radius: var(--radius-pill);
}
</style>
