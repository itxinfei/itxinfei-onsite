<script setup lang="ts">
// 自定义 tabbar：1:1 复刻 docs/prototypes/app.css 的 .tabbar / .tab / .tab__cta
import { onShow } from '@dcloudio/uni-app'
import { useUnreadNotice } from '@/hooks/useUnreadNotice'
import { customTabbarEnable, needHideNativeTabbar, tabbarCacheEnable } from './config'
import { tabbarList, tabbarStore } from './store'

// #ifdef MP-WEIXIN
// 将自定义节点设置成虚拟的（去掉自定义组件包裹层），更加接近Vue组件的表现，能更好的使用flex属性
defineOptions({
  virtualHost: true,
})
// #endif

/**
 * 中间的鼓包 tabbarItem（预约）
 * 口径：docs/prototypes/c-home.html —— 点击进预约入口（技师列表）
 */
function handleClickBulge() {
  // 鼓包目标是 tabBar 页，navigateTo 会报 can not navigateTo a tabbar page，必须 switchTab
  uni.switchTab({
    url: '/pages/therapist/list',
    fail(err) {
      console.error('switchTab therapist/list fail: ', err)
      uni.showToast({ title: '页面打开失败，请重试', icon: 'none' })
    },
  })
}

function handleClick(index: number) {
  // 当前高亮和真实页面都已经是目标 tab 时，不重复跳转
  if (index === tabbarStore.curIdx && tabbarStore.isCurrentRouteTabbarItem(index)) {
    return
  }
  const list = tabbarList.value
  if (!list[index]) {
    return
  }
  if (list[index].isBulge) {
    handleClickBulge()
    return
  }
  const url = list[index].pagePath
  const prevIdx = tabbarStore.curIdx
  tabbarStore.setCurIdx(index)
  const syncTabbarAfterNavigation = () => {
    tabbarStore.syncCurIdxByCurrentPageAsync()
  }
  const restoreTabbarWhenNavigationFailed = () => {
    tabbarStore.setCurIdx(prevIdx)
  }
  if (tabbarCacheEnable) {
    uni.switchTab({
      url,
      success: syncTabbarAfterNavigation,
      fail: restoreTabbarWhenNavigationFailed,
    })
  }
  else {
    uni.navigateTo({
      url,
      success: syncTabbarAfterNavigation,
      fail: restoreTabbarWhenNavigationFailed,
    })
  }
}
// #ifndef MP-WEIXIN || MP-ALIPAY
// 微信有 custom:true 时天然不渲染原生 tabBar，组件内 onLoad 也不生效，无需 hide
onLoad(() => {
  // 解决原生 tabBar 未隐藏导致有2个 tabBar 的问题
  needHideNativeTabbar
  && uni.hideTabBar({
    fail(err) {
      console.error('hideTabBar fail: ', err)
    },
  })
})
// #endif

onMounted(() => {
  // 本组件现在由「tab 页自己渲染一份」（见 App.ku.vue 注释）：挂载即说明当前页就是 tab 页，
  // 高亮直接按当前路由纠正，避免 storage 里存的是上一次停留的 tab 导致首屏高亮错位。
  tabbarStore.syncCurIdxByCurrentPage()
})

// 切回任意 tab（含消息页）时刷新「消息」未读角标，口径见 useUnreadNotice
const { refresh: refreshUnreadNotice } = useUnreadNotice()
onShow(refreshUnreadNotice)

// #ifdef H5
// H5 侧 custom:true 仍会渲染原生 uni-tabbar（只有文字、无图标），与自绘 tabbar 上下叠在一起，
// 原生条白底会盖掉自绘图标的下一半。组件内 onLoad 无效，必须在 mounted 后显式隐藏。
onMounted(() => {
  needHideNativeTabbar
  && uni.hideTabBar({
    fail(err) {
      console.error('hideTabBar fail: ', err)
    },
  })
})
// #endif

// #ifdef MP-ALIPAY
onMounted(() => {
  // 解决支付宝自定义tabbar 未隐藏导致有2个 tabbar 的问题; 注意支付宝很特别，需要在 onMounted 钩子调用
  customTabbarEnable
  && uni.hideTabBar({
    fail(err) {
      console.error('hideTabBar fail: ', err)
    },
  })
})
// #endif
</script>

<template>
  <view v-if="customTabbarEnable" class="tabbar">
    <view
      v-for="(item, index) in tabbarList"
      :key="index"
      :class="item.isBulge ? 'tab__cta' : ['tab', { 'tab--active': tabbarStore.curIdx === index }]"
      hover-class="press-hover"
      :hover-stay-time="80"
      @click="handleClick(index)"
    >
      <!-- 鼓包项：原型 .tab__cta .cta-disc（56px 翠绿圆盘 + 深墨字「预约」） -->
      <view v-if="item.isBulge" class="cta-disc">
        <text class="cta-disc__text">{{ item.text }}</text>
      </view>
      <template v-else>
        <view class="tab__wrap">
          <image
            class="tab__icon"
            :src="tabbarStore.curIdx === index ? item.iconActive : item.icon"
            mode="aspectFit"
          />
          <!-- 角标 -->
          <view v-if="item.badge && item.badge === 'dot'" class="tab__dot" />
          <view v-else-if="item.badge" class="tab__badge">
            {{ Number(item.badge) > 99 ? '99+' : item.badge }}
          </view>
        </view>
        <text class="tab__text">{{ item.text }}</text>
      </template>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/app.css 第 246-256 行（.tabbar / .tab / .tab__cta .cta-disc） */
.tabbar {
  position: fixed;
  bottom: 0;
  left: 50%;
  z-index: var(--z-sticky-nav);
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  width: 100%;
  padding: var(--space-xs) var(--space-xs) calc(var(--space-xs) + env(safe-area-inset-bottom));
  background: color-mix(in oklab, var(--color-paper) 96%, transparent);
  border-top: 1px solid var(--color-rule);
  box-shadow: var(--shadow-pin);
  -webkit-backdrop-filter: blur(var(--glass-blur));
  backdrop-filter: blur(var(--glass-blur));
  transform: translateX(-50%);
  box-sizing: border-box;
}

/* 关闭/降低透明度时 tabbar 变实心，避免底部文字与内容互相干扰（Apple §14） */
@media (prefers-reduced-transparency: reduce) {
  .tabbar {
    background: var(--color-paper);
    -webkit-backdrop-filter: none;
    backdrop-filter: none;
  }
}

/* 桌面浏览器（>移动端宽度）下与页面内容同宽居中，避免 tab 被拉满整个窗口。
 * 断点写字面 391px：CSS @media 条件不支持 var()，令牌值 390 见 tokens.scss。 */
@media (min-width: 391px) {
  .tabbar {
    max-width: var(--mobile);
  }
}

.tab {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
  padding: var(--space-2xs) var(--space-3xs);
  font-size: var(--text-2xs);
  font-weight: 500;
  color: var(--color-muted);
  border-radius: var(--radius-xs);
}

.tab--active {
  font-weight: 600;
  color: var(--color-accent);
}

.tab__wrap {
  position: relative;
  display: grid;
  place-items: center;
}

.tab__icon {
  /* 图标边长只有 16 / 20 / 24 三档（原 23px 为遗留硬值，收进 --icon-lg 档） */
  width: var(--icon-lg);
  height: var(--icon-lg);
}

.tab__text {
  line-height: 1;
}

.tab__dot {
  position: absolute;
  top: calc(-1 * var(--space-2xs));
  right: calc(-1 * var(--space-xs));
  width: 8px;
  height: 8px;
  background: var(--color-alert-text);
  border-radius: 50%;
}

.tab__badge {
  position: absolute;
  top: 0;
  right: calc(-1 * var(--space-md));
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-paper);
  background: var(--color-alert-text);
  border-radius: 999px;
}

/* 中置凸起预约钮：原型 .tabbar 直接子元素（<button>）。
 * 原型 .tab__cta 的 58 高来自浏览器 button 默认 padding 1px 6px；
 * vue 用 view 无默认 padding，须显式补齐，否则 grid 行高只有 56、tabbar 75→73。 */
.tab__cta {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1px var(--space-3xs);
}

.cta-disc {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-on-accent);
  background: var(--color-accent);
  border-radius: 50%;
  box-shadow: var(--shadow-btn);
}

.cta-disc__text {
  line-height: 1;
}
</style>
