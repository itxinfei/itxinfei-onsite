<script setup lang="ts">
// i-carbon-code
import { customTabbarEnable, needHideNativeTabbar, tabbarCacheEnable } from './config'
import { tabbarList, tabbarStore } from './store'
import TabbarItem from './TabbarItem.vue'

// #ifdef MP-WEIXIN
// 将自定义节点设置成虚拟的（去掉自定义组件包裹层），更加接近Vue组件的表现，能更好的使用flex属性
defineOptions({
  virtualHost: true,
})
// #endif

/**
 * 中间的鼓包tabbarItem的点击事件
 */
function handleClickBulge() {
  uni.showToast({
    title: '点击了中间的鼓包tabbarItem',
    icon: 'none',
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
// 因为有了 custom:true， 微信里面不需要多余的hide操作
onLoad(() => {
  // 解决原生 tabBar 未隐藏导致有2个 tabBar 的问题
  needHideNativeTabbar
  && uni.hideTabBar({
    fail(err) {
      console.log('hideTabBar fail: ', err)
    },
    success(res) {
      // console.log('hideTabBar success: ', res)
    },
  })
})
// #endif

// #ifdef MP-ALIPAY
onMounted(() => {
  // 解决支付宝自定义tabbar 未隐藏导致有2个 tabBar 的问题; 注意支付宝很特别，需要在 onMounted 钩子调用
  customTabbarEnable // 另外，支付宝里面，只要是 customTabbar 都需要隐藏
  && uni.hideTabBar({
    fail(err) {
      console.log('hideTabBar fail: ', err)
    },
    success(res) {
      // console.log('hideTabBar success: ', res)
    },
  })
})
// #endif
onMounted(() => {
  // 本组件现在由「tab 页自己渲染一份」（见 App.ku.vue 注释）：挂载即说明当前页就是 tab 页，
  // 高亮按当前路由纠正，避免 storage 里是上一次停留的 tab 导致首屏高亮错位。
  tabbarStore.syncCurIdxByCurrentPage()
})
// 54 T-P0-1：选中色统一品牌墨绿（原 fallback 蓝 --color-icon-blue 违规）
const activeColor = 'var(--color-accent-ink)'
const inactiveColor = 'var(--color-muted)'
function getColorByIndex(index: number) {
  return tabbarStore.curIdx === index ? activeColor : inactiveColor
}
</script>

<template>
  <!-- 根节点只做 v-if 容器，不占流高度：tabbar 本体是 fixed，页面底部让位由
       .page--inset / .page--scroll 的 padding-bottom（--tabbar-h）负责。
       原先根节点带 h-50px pb-safe，会把 tabbar 所在位置撑出 50px 空白——
       放在页面首行时表现为顶部一块灰条。 -->
  <view v-if="customTabbarEnable">
    <view class="border-and-fixed bg-white" @touchmove.stop.prevent>
      <view class="h-50px flex items-center">
        <view
          v-for="(item, index) in tabbarList" :key="index"
          class="flex flex-1 flex-col items-center justify-center"
          :style="{ color: getColorByIndex(index) }"
          @click="handleClick(index)"
          hover-class="tabbar-hover"
          :hover-stay-time="60"
        >
          <view v-if="item.isBulge" class="relative">
            <!-- 中间一个鼓包tabbarItem的处理 -->
            <view class="bulge">
              <TabbarItem :item="item" :index="index" class="text-center" is-bulge />
            </view>
          </view>
          <TabbarItem v-else :item="item" :index="index" class="relative px-3 text-center" />
        </view>
      </view>

      <view class="pb-safe" />
    </view>
  </view>
</template>

<style scoped lang="scss">
.border-and-fixed {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  /* H5 浮动 tabbar 层：必须低于 --z-modal（400），否则底部弹层/遮罩被 tabbar 盖住，
   * 弹层底部按钮点不到（收入页筛选面板实测被 tabbar 拦断指针）。 */
  z-index: var(--z-sticky-nav);
  border-top: var(--rule-hair) solid var(--color-rule);
  box-sizing: border-box;
}

/* TabBar 按压反馈：小程序 / App 端 view 不支持 :active，统一走 hover-class。
 * 只降透明度不缩放——固定定位下的 scale 会牵动鼓包与安全区的视觉位置。 */
.tabbar-hover {
  opacity: 0.6;
}

/* 桌面浏览器（>移动端宽度）下与页面内容同宽居中。
 * 断点写字面 391px：CSS @media 条件不支持 var()，令牌值 390 见 tokens.scss。 */
@media (min-width: 391px) {
  .border-and-fixed {
    left: 50%;
    right: auto;
    width: var(--mobile);
    transform: translateX(-50%);
  }
}
// 中间鼓包的样式
.bulge {
  position: absolute;
  top: -20px;
  left: 50%;
  transform-origin: top center;
  transform: translateX(-50%) scale(0.5) translateY(-33%);
  display: flex;
  justify-content: center;
  align-items: center;
  width: 250rpx;
  height: 250rpx;
  border-radius: 50%;
  background-color: var(--color-paper);
  box-shadow: inset 0 0 0 1px var(--color-rule);
  transition: transform var(--dur-micro) var(--ease-out);

  &:active {
    // 中间鼓包是 tabbar 唯一的强调动作，给按下反馈（Apple §1：pointer-down 即生效）
    transform: translateX(-50%) scale(0.47) translateY(-33%);
  }
}
</style>
