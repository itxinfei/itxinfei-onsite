<script lang="ts" setup>
/* 首页通栏绿头（自 pages/index/index.vue 拆出，2026-11-26 第 199 批）
 * props: cityName —— C 端城市名，接口降级时由父级给默认值
 * emits: city / notify / order / search / kk —— 交互交给页面，组件不直连路由
 * 拆分：数据背书 hero-proof、服务金刚 hero-kk 各自成组件（13 §19.2 单文件 ≤400 行）
 * 样式：原型 c-home.html .hero 段，单位保持 px（H5 1:1）
 */
import type { IKingkongSlot } from '@/api/types/home'
import HeroKk from './hero-kk.vue'
import HeroProof from './hero-proof.vue'

defineOptions({ name: 'HomeHero' })

defineProps<{
  cityName: string
  merchantCount?: number
  therapistCount?: number
  kingkongSlots: IKingkongSlot[]
  slotsLoading: boolean
  slotsError: boolean
}>()
const emit = defineEmits<{
  city: []
  notify: []
  order: []
  search: []
  pick: [IKingkongSlot]
  retrySlots: []
}>()
</script>

<template>
  <header class="hero">
    <view class="top__bar hero__aux">
      <view class="city" hover-class="press-hover" :hover-stay-time="80" @tap="emit('city')">
        <text>{{ cityName }}</text>
        <image class="icon" src="/static/proto/icons/i-06.svg" mode="aspectFit" />
      </view>
      <view class="brand">
        <image class="brand__logo" src="/static/proto/logo/图形标-白负形.png" mode="aspectFit" />
        <text class="wordmark">心飞到家</text>
      </view>
      <view class="top__actions">
        <view class="icon-btn" aria-label="消息通知" hover-class="press-hover" :hover-stay-time="80" @tap="emit('notify')">
          <image class="icon" src="/static/proto/icons/bell.svg" mode="aspectFit" />
        </view>
        <view class="top__order is-live" hover-class="press-hover" :hover-stay-time="80" @tap="emit('order')">
          <image class="icon" src="/static/proto/icons/order-phone.svg" mode="aspectFit" />
          <text>我的订单</text>
        </view>
      </view>
    </view>

    <!-- 用 button 承载是为拿到原生可聚焦语义；uni 的 button 没有 HTML 的 type="button"，
       取值只有 default/primary/warn，故不写 type 属性 -->
    <button
      class="search-entry hero__aux"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="emit('search')"
    >
      <image class="search-entry__icon" src="/static/proto/icons/search.svg" mode="aspectFit" />
      <text class="search-entry__text">搜索技师、肩颈推拿或商圈</text>
      <view class="search-entry__near">
        <image class="icon" src="/static/proto/icons/i-65.svg" mode="aspectFit" />
        <text>附近</text>
      </view>
    </button>

    <view class="hero__intro">
      <image class="hero__city" src="/static/proto/icons/city-skyline.svg" mode="aspectFit" />
      <view class="hero__spokes">
        <view class="avatar">
          <image src="/static/proto/avatars/spokesperson.png" mode="aspectFit" />
        </view>
        <text class="spokes-text">漂亮姑娘·为自己代言</text>
      </view>
      <view class="hero__title">
        <text class="h1">心飞到家</text>
        <text class="slogan">专业推拿 · 就在心飞</text>
      </view>
      <HeroProof :merchant-count="merchantCount" :therapist-count="therapistCount" />
    </view>

    <HeroKk
      :slots="kingkongSlots"
      :loading="slotsLoading"
      :error="slotsError"
      @pick="emit('pick', $event)"
      @retry="emit('retrySlots')"
    />
  </header>
</template>

<style lang="scss" scoped>
.hero {
  position: relative;
  /* 状态栏避让：custom 导航绿头从屏幕顶开始，口径同技师端 hero */
  padding: calc(env(safe-area-inset-top) + var(--space-md)) var(--page-gutter) 0;
  overflow: hidden;
  color: var(--color-ink-inverse);
  background: var(--color-accent-gradient);
  border-radius: 0 0 50% 50% / 0 0 9px 9px;

  /* 首屏第一个区块立即入场（idx-rise 定义在全局 style/app-shell.scss） */
  animation: idx-rise var(--dur-long) var(--ease-out) both;
}

@media (prefers-reduced-motion: reduce) {
  .hero {
    animation: none;
  }
}

/* 真机首屏折叠顶部 3 秒区（原型口径，恢复时删此行） */
.hero .top__bar.hero__aux {
  display: none;
}

.top__bar {
  position: relative;
  display: flex;
  gap: var(--space-sm);
  align-items: center;
}

.city {
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
  padding: var(--space-2xs) var(--space-xs);
  margin-left: calc(-1 * var(--space-xs));
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink-inverse);

  .icon {
    width: 12px;
    height: 12px;
  }
}

.brand {
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;

  .brand__logo {
    width: 26px;
    height: 26px;
    border-radius: var(--radius-xs);
  }

  .wordmark {
    font-size: var(--text-md);
    font-weight: 700;
    letter-spacing: 0.04em;
    color: var(--color-ink-inverse);
  }
}

.top__actions {
  display: flex;
  gap: var(--space-3xs);
  align-items: center;
  margin-left: auto;
}

/* 顶部图标钮文件名只定图标尺寸：壳（38×38 + 44×44 热区）与角标位全局
   controls.scss 已承载，页面不再复制一份。21px 收进 --icon-md 一档（图标只有 16/20/24）。 */
.top__actions .icon-btn .icon {
  width: var(--icon-md);
  height: var(--icon-md);
}

.top__order {
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
  height: 38px;
  padding: 0 var(--space-xs);
  font-size: var(--text-sm);
  /* 裸 oklch 收敛（54 U-P1-2）：白 92% → color-mix，与项目 oklab 口径一致 */
  color: color-mix(in oklab, var(--color-paper) 92%, transparent);
  border-radius: var(--radius-pill);

  .icon {
    width: 18px;
    height: 18px;
  }

  &.is-live {
    color: var(--color-accent-ink);
    background: color-mix(in oklab, var(--color-paper) 92%, transparent);
  }
}

/* 搜索框（压在绿头下缘，app.css .search-entry） */
.hero .search-entry {
  position: relative;
  z-index: 1;
  display: flex;
  gap: var(--space-xs);
  align-items: center;
  min-height: var(--control-h-touch);
  width: 100%;
  padding: 0 var(--space-sm);
  margin: var(--space-sm) 0 0;
  font: inherit;
  font-size: var(--text-md);
  text-align: left;
  color: var(--color-muted);
  background: var(--color-paper);
  border: 0;
  border-radius: var(--radius-pill);

  .search-entry__icon {
    flex: none;
    width: var(--icon-sm);
    height: var(--icon-sm);
  }

  .search-entry__text {
    flex: 1;
  }

  .search-entry__near {
    display: inline-flex;
    gap: var(--space-2xs);
    align-items: center;
    margin-left: auto;
    font-size: var(--text-xs);
    font-weight: 600;
    color: var(--color-accent-ink);

    /* 原型 .search-entry svg 统一 --icon-sm（16），覆盖 <svg width=12> 属性值；
     * 写 12 会让「附近」胶囊窄 4px（实测 40 vs 44） */
    .icon {
      width: var(--icon-sm);
      height: var(--icon-sm);
    }
  }
}

/* 品牌心智：城市剪影 + 代言人竖排 slogan + 主标 */
.hero__intro {
  position: relative;
  margin-top: var(--geo-hero-intro-gap);
}

.hero__title {
  position: relative;
  z-index: 1;
  display: flex;
  flex-wrap: nowrap;
  gap: 3px;
  align-items: baseline;

  .h1 {
    font-family: var(--font-display);
    font-size: var(--text-xl);
    font-weight: 900;
    line-height: 0.95;
    letter-spacing: -0.035em;
    color: var(--color-on-accent);
    white-space: nowrap;
  }

  .slogan {
    font-size: var(--text-2xs);
    color: var(--color-on-accent);
    white-space: nowrap;
  }
}

.hero__city {
  position: absolute;
  top: 38px;
  left: var(--space-2xs);
  z-index: 0;
  width: 152px;
  height: 52px;
  pointer-events: none;
}

.hero__spokes {
  position: absolute;
  top: -3px;
  right: 0;
  z-index: 1;
  display: flex;
  gap: 3px;
  align-items: flex-end;

  .avatar {
    width: 85px;
    height: 105px;
    overflow: hidden;
    background: transparent;
    border-radius: 0;

    /* 原型 .avatar img = contain + top center；uni-image 内部 div 默认
     * background-position: center center，需一并穿透覆盖，否则人像垂直居中、
     * 头部落点与原型不一致。 */
    :deep(uni-image) {
      width: 100%;
      height: 100%;
      object-fit: contain;
      object-position: top center;
    }

    :deep(uni-image > div) {
      /* 该 div 的 background-position 是 uni-image 内联写入的，外部规则需 !important 覆盖 */
      background-position: top center !important;
    }

    :deep(uni-image img) {
      object-fit: contain;
      object-position: top center;
    }
  }

  .spokes-text {
    /* 竖排末字后的 letter-spacing 会把字宽撑出容器 1px（实测 scrollWidth 15 > clientWidth 14），
     * 末端补等量 padding 抵消，避免右边缘被 hero 的 overflow:hidden 削掉字脚。 */
    padding-right: 0.04em;
    font-size: var(--text-2xs);
    line-height: 1.3;
    color: var(--color-on-accent);
    letter-spacing: 0.04em;
    writing-mode: vertical-rl;
  }
}
</style>
