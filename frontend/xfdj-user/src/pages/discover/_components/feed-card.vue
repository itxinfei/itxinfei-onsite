<script lang="ts" setup>
/**
 * 发现页 · 瀑布流卡片（原型 c-discover.html `.card--feed`：封面 + 视频角标 + 标题两行 + 作者/分类/浏览量）。
 *
 * props: feed —— { kind, cover, title, author?, tag?, cat?, views }
 * emits: open —— 点卡片（提示文案由页面按 feed.tip 给）
 * 依赖：共享 `.card`（卡片外观）；本组件私有 `.card__*`。
 */
defineOptions({ name: 'FeedCard' })

interface IFeed {
  kind: 'post' | 'video'
  cover: string
  title: string
  author?: string
  tag?: string
  cat?: string
  views: string
}

defineProps<{ feed: IFeed }>()
const emit = defineEmits<{ open: [] }>()
</script>

<template>
  <view class="card card--feed" hover-class="press-hover" :hover-stay-time="80" @tap="emit('open')">
    <view class="card__cover">
      <view v-if="feed.kind === 'video'" class="card__badge">
        <image class="icon" src="/static/proto/icons/i-06.svg" mode="aspectFit" />
        <text>视频</text>
      </view>
      <image class="card__img" :src="feed.cover" lazy-load mode="aspectFill" />
    </view>
    <view class="card__body">
      <text class="card__title">{{ feed.title }}</text>
      <view class="card__meta">
        <template v-if="feed.author">
          <view class="card__avatar">
            <image class="icon" src="/static/proto/icons/i-16.svg" mode="aspectFit" />
          </view>
          <text class="card__author">{{ feed.author }}</text>
          <text v-if="feed.tag" class="card__tag">{{ feed.tag }}</text>
        </template>
        <view v-else-if="feed.cat" class="card__cat">
          <image class="icon" src="/static/proto/icons/i-sparkle-accent.svg" mode="aspectFit" />
          <text>{{ feed.cat }}</text>
        </view>
        <view class="card__views">
          <image class="icon" src="/static/proto/icons/i-eye-muted.svg" mode="aspectFit" />
          <text>{{ feed.views }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-discover.html <style>（组件私有；封面高走 --geo-discover-cover） */
.card--feed {
  margin-bottom: var(--space-sm);
  overflow: hidden;
  break-inside: avoid;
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
}

/* 六卡等宽等高：封面统一 --geo-discover-cover(175px)，标题固定两行高、作者行固定高 */
.card__cover {
  position: relative;
  display: grid;
  place-items: center;
  width: 100%;
  height: var(--geo-discover-cover);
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
  color: var(--color-ink-inverse);
  opacity: 0.5;
}

.card__badge {
  position: absolute;
  top: var(--space-sm);
  right: var(--space-sm);
  z-index: 2;
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
  padding: var(--space-3xs) var(--space-xs);
  font-size: var(--text-2xs);
  font-weight: 500;
  color: var(--color-ink-inverse);
  background: var(--color-ink-2);
  border-radius: var(--radius-pill);
}

.card__badge .icon {
  width: 12px;
  height: 12px;
  color: var(--color-ink-inverse);
  opacity: 1;
}

.card__body {
  padding: var(--space-tight) var(--space-xs);
}

.card__title {
  display: -webkit-box;
  overflow: hidden;
  font-size: var(--text-md);
  font-weight: 700;
  line-height: var(--leading-snug);
  color: var(--color-ink);
  text-overflow: ellipsis;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  min-height: 2.7em;
}

.card__meta {
  display: flex;
  gap: var(--space-2xs);
  align-items: center;
  height: 20px;
  margin-top: 3px;
  overflow: hidden;
}

.card__avatar {
  display: grid;
  flex: none;
  place-items: center;
  width: 18px;
  height: 18px;
  overflow: hidden;
  background: var(--color-accent-mid);
  border-radius: 50%;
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
  font-size: var(--text-2xs);
  font-weight: 600;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-xs);
}

.card__views {
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
  margin-left: auto;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.card__views .icon {
  width: 15px;
  height: 15px;
}

.card__cat {
  display: inline-flex;
  flex: none;
  gap: var(--space-2xs);
  align-items: center;
  font-size: var(--text-xs);
  font-weight: 500;
  color: var(--color-accent-ink);
}

.card__cat .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}
</style>
