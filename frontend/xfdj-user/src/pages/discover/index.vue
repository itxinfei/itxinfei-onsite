<script lang="ts" setup>
/**
 * 心飞到家 · C 端「发现」页
 * 复刻 docs/prototypes/c-discover.html
 * 结构：page-head--soft（分类横滑 Tab）→ masonry 双列瀑布流（六卡）
 * 口径：分类 Tab 仅「推荐」可用，其余按原型 data-tip 提示「后续版本开放」
 * 拆分：分类 Tab 与瀑布流卡片各自成组件（13 §19.2 页面 ≤400 行）。
 */
import FgTabbar from '@/tabbar/index.vue'
import { ref } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import DiscoverTabs from './_components/discover-tabs.vue'
import FeedCard from './_components/feed-card.vue'

defineOptions({ name: 'Discover' })

definePage({
  style: {
    // 自绘 page-head--soft，隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '发现',
    enablePullDownRefresh: true,
  },
})

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

const activeCat = ref('recommend')

function handlePick(cat: { key: string, tip: string }) {
  if (cat.key !== 'recommend')
    say(cat.tip)
}

/* ---- 发现流（原型 6 卡示例数据）---- */
interface IFeed {
  kind: 'post' | 'video'
  cover: string
  title: string
  author?: string
  tag?: string
  cat?: string
  views: string
  tip: string
}

const feeds: IFeed[] = [
  {
    kind: 'post',
    cover: '/static/proto/discover/cover-a.jpg',
    title: '步履不停，终见花开：我在心飞的淬炼与新生',
    author: '唐安欣',
    tag: '可服务',
    views: '438.9w',
    tip: '文章详情在后续版本开放',
  },
  {
    kind: 'post',
    cover: '/static/proto/discover/cover-b.jpg',
    title: '手心生温，脚下有根',
    author: '张涵馨',
    tag: '可服务',
    views: '10.5w',
    tip: '文章详情在后续版本开放',
  },
  {
    kind: 'video',
    cover: '/static/proto/discover/cover-c.jpg',
    title: '睡姿有讲究，一觉天亮不是梦',
    cat: '健康课堂',
    views: '178.1w',
    tip: '视频详情在后续版本开放',
  },
  {
    kind: 'post',
    cover: '/static/proto/discover/cover-d.jpg',
    title: '“狂飙”之路：心飞岁月里的笑与泪',
    author: '陈佩',
    tag: '可服务',
    views: '296.7w',
    tip: '文章详情在后续版本开放',
  },
  {
    kind: 'post',
    cover: '/static/proto/discover/cover-e.jpg',
    title: '心飞公益行｜爱心托晚晴，重阳暖银龄',
    cat: '心飞公益',
    views: '121.4w',
    tip: '公益详情在后续版本开放',
  },
  {
    kind: 'post',
    cover: '/static/proto/discover/cover-f.jpg',
    title: '出彩手艺人：讲心飞姑娘的真实故事',
    author: '手艺人合集',
    tag: '可服务',
    views: '86.2w',
    tip: '文章详情在后续版本开放',
  },
]

onPullDownRefresh(() => uni.stopPullDownRefresh())
</script>

<template>
  <view class="app">
    <FgTabbar />
    <text class="visually-hidden">发现</text>

    <DiscoverTabs v-model="activeCat" @pick="handlePick" />

    <view class="masonry rise" aria-label="发现图文流">
      <FeedCard
        v-for="feed in feeds"
        :key="feed.title"
        :feed="feed"
        @open="say(feed.tip)"
      />
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-discover.html <style>
 * 共享类（.app / .page-head--soft / .tab-item / .card / .visually-hidden）见全局样式。 */

/* 双列瀑布流（原型 .masonry：columns 2 + 列距 12 + 左右 12） */
.masonry {
  padding: 0 var(--space-sm);
  columns: 2;
  column-gap: var(--space-sm);
}
</style>
