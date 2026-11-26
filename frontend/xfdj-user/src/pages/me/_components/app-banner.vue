<!-- 我的 · APP 下载 banner（标题 + 商店搜索条 + 右侧手机插画）。纯展示，无 props / emits。 -->
<template>
  <section class="banner-card rise rise--d5" aria-label="APP 下载地址">
    <view class="banner-title">
      心飞到家官方APP<text class="em">下载地址</text>
    </view>
    <view class="banner-search">
      <image class="icon" src="/static/proto/icons/i-search-muted.svg" mode="aspectFit" />
      <text class="banner-url num">anmo.com</text>
    </view>
    <image class="banner-art" src="/static/proto/banner/banner-phone.jpg" mode="aspectFill" />
  </section>
</template>

<style lang="scss" scoped>
.banner-card {
  position: relative;
  height: var(--geo-banner-card-h);
  margin: var(--space-xs) var(--page-gutter) 0;
  padding: var(--space-xs) var(--space-md);
  overflow: hidden;
  background: var(--color-banner-grad);
  border-radius: var(--radius-card);
}

.banner-title {
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink);

  .em {
    font-style: normal;
    color: var(--color-accent-deep);
  }
}

.banner-search {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  min-height: 32px;
  margin-top: var(--space-xs);
  padding: 0 var(--space-md);
  background: var(--color-paper);
  border: 1.5px solid var(--color-accent);
  border-radius: var(--radius-pill);

  .icon {
    width: 18px; /* 原型搜索图标 18×18，1:1 保留 */
    height: 18px;
  }
}

.banner-url {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}

.banner-art {
  position: absolute;
  right: var(--space-md);
  bottom: 0;
  width: 84px;
  height: 84px;
  opacity: 0.95;
  object-fit: cover;
  object-position: top right;
}
</style>
