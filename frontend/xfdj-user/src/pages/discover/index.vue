<script lang="ts" setup>
/**
 * 发现 —— 复刻 docs/prototypes/c-discover.html
 * 结构：page-head--soft（分类横滑 Tab）→ masonry 双列瀑布流（card--feed 六卡）
 * 口径：分类 Tab 仅「推荐」可用，其余 4 项按原型 data-tip 提示「后续版本开放」。
 */
import { ref } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'

defineOptions({ name: 'Discover' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '发现',
    enablePullDownRefresh: true,
  },
})

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

// ---- 分类 Tab（原型 5 项，仅推荐可用）----
const cats = [
  { key: 'recommend', label: '推荐', tip: '当前选中：推荐' },
  { key: 'city', label: '同城商户', tip: '同城商户在后续版本开放' },
  { key: 'class', label: '健康课堂', tip: '健康课堂在后续版本开放' },
  { key: 'tech', label: '出彩手艺人', tip: '出彩手艺人在后续版本开放' },
  { key: 'public', label: '公益', tip: '公益在后续版本开放' },
]
const activeCat = ref('recommend')

function pickCat(key: string, tip: string) {
  activeCat.value = key
  if (key !== 'recommend')
    say(tip)
}

// ---- 发现流（原型 6 卡）----
type FeedKind = 'post' | 'video'
interface IFeed {
  kind: FeedKind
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
    <text class="visually-hidden">发现</text>
    <view class="page-head page-head--soft">
      <view class="cat-tabs" role="tablist" aria-label="发现分类">
        <view
          v-for="c in cats"
          :key="c.key"
          class="tab-item cat-tab"
          :class="{ 'is-on': activeCat === c.key }"
          role="tab"
          :aria-selected="activeCat === c.key"
          @tap="pickCat(c.key, c.tip)"
          hover-class="press-hover"
          :hover-stay-time="80"
        >
          <text>{{ c.label }}</text>
        </view>
      </view>
    </view>

    <view class="masonry" aria-label="发现图文流">
      <view v-for="(f, i) in feeds" :key="i" class="card card--feed" @tap="say(f.tip)" hover-class="press-hover" :hover-stay-time="80">
        <view class="card__cover">
          <view v-if="f.kind === 'video'" class="card__badge">
            <image class="icon" src="/static/proto/icons/i-06.svg" mode="aspectFit" />
            <text>视频</text>
          </view>
          <image class="card__img" :src="f.cover" lazy-load mode="aspectFill" />
        </view>
        <view class="card__body">
          <text class="card__title">{{ f.title }}</text>
          <view class="card__meta">
            <template v-if="f.author">
              <view class="card__avatar">
                <image class="icon" src="/static/proto/icons/i-16.svg" mode="aspectFit" />
              </view>
              <text class="card__author">{{ f.author }}</text>
              <text v-if="f.tag" class="card__tag">{{ f.tag }}</text>
            </template>
            <view v-else-if="f.cat" class="card__cat">
              <image class="icon" src="/static/proto/icons/i-sparkle-accent.svg" mode="aspectFit" />
              <text>{{ f.cat }}</text>
            </view>
            <view class="card__views">
              <image class="icon" src="/static/proto/icons/i-eye-muted.svg" mode="aspectFit" />
              <text>{{ f.views }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 顶部浅绿 + 分类横滑 Tab */
.cat-tabs {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  overflow-x: auto;
  scrollbar-width: none;
  isolation: isolate;
}

.cat-tabs::-webkit-scrollbar {
  display: none;
}

.cat-tab {
  position: relative;
  padding: var(--space-xs) 0;
  text-align: center;
  white-space: nowrap;
  color: var(--color-ink-2);
  font-size: var(--text-md);
  font-weight: 500;
}

.cat-tab.is-on {
  color: var(--color-ink);
  font-weight: 800;
}

.cat-tab.is-on::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: var(--space-xs);
  border-radius: var(--radius-pill);
  background: var(--color-accent-mid);
  z-index: -1;
}

/* 双列瀑布流 */
.masonry {
  columns: 2;
  column-gap: var(--space-sm);
  padding: 0 var(--space-sm);
}

.card--feed {
  break-inside: avoid;
  margin-bottom: var(--space-sm);
  overflow: hidden;
}

/* 六卡等宽等高：封面统一 --geo-discover-cover(175px)，标题固定两行高、作者行固定高 */
.card__cover {
  position: relative;
  width: 100%;
  height: var(--geo-discover-cover);
  display: grid;
  place-items: center;
  background: var(--color-cover);
}

.card__img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.card__cover .icon {
  width: 44px;
  height: 44px;
  opacity: 0.5;
  color: var(--color-ink-inverse);
}

.card__badge {
  position: absolute;
  top: var(--space-sm);
  right: var(--space-sm);
  z-index: 2;
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  padding: var(--space-3xs) var(--space-xs);
  border-radius: var(--radius-pill);
  background: var(--color-ink-2);
  color: var(--color-ink-inverse);
  font-size: var(--text-2xs);
  font-weight: 500;
}

.card__badge .icon {
  width: 12px;
  height: 12px;
  opacity: 1;
  color: var(--color-ink-inverse);
}

.card__body {
  padding: 6px var(--space-xs);
}

.card__title {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  line-height: var(--leading-snug);
  color: var(--color-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  min-height: 2.7em;
}

.card__meta {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: 3px;
  height: 20px;
  overflow: hidden;
}

.card__avatar {
  flex: none;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--color-accent-mid);
  display: grid;
  place-items: center;
  overflow: hidden;
}

.card__avatar .icon {
  width: 14px;
  height: 14px;
  color: var(--color-accent-ink);
}

.card__author {
  flex: none;
  font-size: var(--text-xs);
  font-weight: 500;
  color: var(--color-ink);
}

.card__tag {
  flex: none;
  padding: 1px var(--space-2xs);
  border-radius: var(--radius-xs);
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
  font-size: var(--text-2xs);
  font-weight: 600;
}

.card__views {
  margin-left: auto;
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  color: var(--color-muted);
  font-size: var(--text-xs);
}

.card__views .icon {
  width: 15px;
  height: 15px;
}

.card__cat {
  flex: none;
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-xs);
  font-weight: 500;
  color: var(--color-accent-ink);
}

.card__cat .icon {
  width: 16px;
  height: 16px;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：瀑布流加载即一次轻升（仅一次）。
 * 点按反馈：分类 Tab 与瀑布流卡片按下微缩，过渡走令牌。 */
@keyframes disc-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.masonry {
  animation: disc-rise var(--dur-long) var(--ease-out) both;
}

.cat-tab {
  transition:
    color var(--dur-micro) var(--ease-out),
    transform var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    color: var(--color-accent-deep);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.94);
  }
}

.card--feed {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-lift);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.985);
    box-shadow: var(--shadow-lift);
  }
}
</style>
