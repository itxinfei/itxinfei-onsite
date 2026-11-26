<script lang="ts" setup>
/* 首页通栏绿头（自 pages/index/index.vue 拆出，2026-11-26 第 199 批）
 * props: cityName —— C 端城市名，接口降级时由父级给默认值
 * emits: city / notify / order / search / kk —— 交互交给页面，组件不直连路由
 * 样式：原型 c-home.html .hero 段，单位保持 px（H5 1:1）
 */
defineOptions({ name: 'HomeHero' })

defineProps<{ cityName: string }>()
const emit = defineEmits<{ city: []; notify: []; order: []; search: []; kk: [] }>()

const kkItems = [
  { name: '心飞骏卡', icon: '/static/proto/icons/kk-card-w.svg' },
  { name: '商户入驻', icon: '/static/proto/icons/kk-merchant-w.svg' },
  { name: '收藏商户', icon: '/static/proto/icons/kk-fav-w.svg' },
  { name: '我浏览过', icon: '/static/proto/icons/kk-history-w.svg' },
]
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
        <text class="badge">3</text>
      </view>
      <view class="top__order is-live" hover-class="press-hover" :hover-stay-time="80" @tap="emit('order')">
        <image class="icon" src="/static/proto/icons/order-phone.svg" mode="aspectFit" />
        <text>进行中</text>
      </view>
    </view>
  </view>

  <view class="search-entry hero__aux" hover-class="press-hover" :hover-stay-time="80" @tap="emit('search')">
    <image class="search-entry__icon" src="/static/proto/icons/search.svg" mode="aspectFit" />
    <text class="search-entry__text">搜索技师、肩颈推拿或商圈</text>
    <view class="search-entry__near">
      <image class="icon" src="/static/proto/icons/i-65.svg" mode="aspectFit" />
      <text>附近</text>
    </view>
  </view>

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
    <view class="hero__proof">
      <view class="proof-pill">
        <text>已覆盖全城 </text>
        <text class="b">30+</text>
        <text> 服务片区</text>
      </view>
      <view class="proof-row">
        <text>注册用户超 </text>
        <text class="b">1.2 万人</text>
      </view>
      <view class="proof-row">
        <text>认证技师 </text>
        <text class="b">800+</text>
        <text> 位</text>
      </view>
    </view>
  </view>

  <view class="hero__kk">
    <view
      v-for="item in kkItems"
      :key="item.name"
      class="hkk hkk--soon"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="emit('kk')"
    >
      <image class="hkk__icon" :src="item.icon" mode="aspectFit" />
      <text class="hkk__name">{{ item.name }}</text>
    </view>
  </view>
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
}

/* 真机首屏折叠顶部 3 秒区（原型口径，恢复时删此行） */
.hero .top__bar.hero__aux {
  display: none;
}

.top__bar {
  position: relative;
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.city {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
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
  align-items: center;
  gap: var(--space-2xs);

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
  align-items: center;
  gap: var(--space-3xs);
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
  align-items: center;
  gap: var(--space-2xs);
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
  align-items: center;
  gap: var(--space-xs);
  min-height: var(--control-h);
  padding: 0 var(--space-sm);
  margin: var(--space-sm) 0 0;
  font-size: var(--text-md);
  color: var(--color-muted);
  background: var(--color-paper);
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
    align-items: center;
    gap: var(--space-2xs);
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

/* 品牌心智 + 数据背书 */
.hero__intro {
  position: relative;
  margin-top: var(--geo-hero-intro-gap);
}

.hero__title {
  position: relative;
  z-index: 1;
  display: flex;
  flex-wrap: nowrap;
  align-items: baseline;
  gap: 3px;

  .h1 {
    font-family: var(--font-display);
    font-size: var(--text-xl);
    font-weight: 900;
    line-height: 0.95;
    letter-spacing: -0.035em;
    white-space: nowrap;
  }

  .slogan {
    font-size: var(--text-2xs);
    color: color-mix(in oklab, var(--color-paper) 88%, transparent);
    white-space: nowrap;
  }
}

.hero__proof {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  width: 156px;
  margin: var(--geo-proof-gap) auto 0;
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
  align-items: flex-end;
  gap: 3px;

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
    color: color-mix(in oklab, var(--color-paper) 72%, transparent);
    letter-spacing: 0.04em;
    writing-mode: vertical-rl;
  }
}

.proof-row {
  display: flex;
  align-items: center;
  gap: var(--space-3xs);
  font-size: var(--text-md);
  line-height: 1.05;
  color: color-mix(in oklab, var(--color-paper) 96%, transparent);
  text-shadow: 0 1px 3px color-mix(in oklab, var(--color-ink) 55%, transparent);
  white-space: nowrap;

  .b {
    font-family: var(--font-num);
    font-size: var(--text-base);
    font-weight: 800;
    color: var(--color-paper);
  }
}

.proof-pill {
  display: inline-flex;
  flex: none;
  align-items: center;
  justify-content: center;
  gap: var(--space-3xs);
  height: 20px;
  padding: 0 var(--space-xs);
  font-size: var(--text-2xs);
  font-weight: 700;
  color: var(--color-accent-ink);
  white-space: nowrap;
  background: var(--glass-bg-strong);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-pill);
  -webkit-backdrop-filter: blur(var(--glass-blur));
  backdrop-filter: blur(var(--glass-blur));
  box-shadow: 0 2px 8px -4px color-mix(in oklab, var(--color-ink) 22%, transparent);

  .b {
    font-family: var(--font-num);
    color: var(--color-alert-strong);
  }
}

/* 服务金刚（苹果式磨砂玻璃卡片嵌于绿头下缘，对齐心飞真机/原型 c-home.html） */
.hero__kk {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0;
  padding: 7px 7px 6px;
  margin: var(--space-tight) 0 0;
  background: var(--color-hero-glass);
  border-radius: 10px 10px 0 0;
  -webkit-backdrop-filter: blur(var(--glass-blur)) saturate(1.15);
  backdrop-filter: blur(var(--glass-blur)) saturate(1.15);
  box-shadow: 0 6px 14px var(--color-hero-shadow);

  /* 上 + 左 + 右 1px 边框：圆角色条沿 10px 圆角连续，底部由绿头弧线裁断。
       #000 在这里只是 mask 的 alpha 占位（不产生可见颜色），不是色值，审计时不计裸色。 */
  &::before {
    content: '';
    position: absolute;
    inset: 0;
    z-index: 3;
    padding: 1px 1px 0;
    border-radius: 10px 10px 0 0;
    background: var(--color-hero-edge);
    -webkit-mask:
      linear-gradient(#000 0 0) content-box,
      linear-gradient(#000 0 0);
    -webkit-mask-composite: xor;
    mask:
      linear-gradient(#000 0 0) content-box,
      linear-gradient(#000 0 0);
    mask-composite: exclude;
    pointer-events: none;
  }
}

.hkk {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-tight);
  /* 原型是 <button>，UA 默认内边距 1px 6px（实测 .hkk 高 48 = 1+28+6+12+1）
   * vue 用 view 无内边距只有 46，补回使 .hero__kk 高度 61 与原型一致 */
  padding: 1px 6px;
  min-width: 0;
  text-align: center;

  .hkk__icon {
    width: 28px;
    height: 28px;
  }

  .hkk__name {
    font-size: var(--text-xs);
    line-height: 1;
    white-space: nowrap;
  }
}

/* 首屏第一个区块立即入场（idx-rise 定义在全局 style/app-shell.scss） */
.hero {
  animation: idx-rise var(--dur-long) var(--ease-out) both;
}

@media (prefers-reduced-motion: reduce) {
  .hero {
    animation: none;
  }
}
</style>
