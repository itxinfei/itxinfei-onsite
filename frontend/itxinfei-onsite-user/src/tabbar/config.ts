import type { TabBar } from '@uni-helper/vite-plugin-uni-pages'
import type { CustomTabBarItem, NativeTabBarItem } from './types'

/**
 * tabbar 选择的策略，更详细的介绍见 tabbar.md 文件
 * 0: 'NO_TABBAR' `无 tabbar`
 * 1: 'NATIVE_TABBAR' `原生 tabbar`
 * 2: 'CUSTOM_TABBAR' `自定义 tabbar`
 *
 * 温馨提示：本文件的任何代码更改了之后，都需要重新运行，否则 pages.json 不会更新导致配置不生效
 */
export const TABBAR_STRATEGY_MAP = {
  NO_TABBAR: 0,
  NATIVE_TABBAR: 1,
  CUSTOM_TABBAR: 2,
}

export const selectedTabbarStrategy = TABBAR_STRATEGY_MAP.CUSTOM_TABBAR

// 原生 tabbar 不支持运行时按角色动态变更；要按角色动态显示/隐藏，必须切换到自定义 tabbar
// 口径：对齐心飞真机 / docs/prototypes/c-home.html —— 首页 / 发现 / 预约(鼓包) / 消息 / 我的
export const nativeTabbarList: NativeTabBarItem[] = [
  {
    iconPath: 'static/tabbar/home.png',
    selectedIconPath: 'static/tabbar/homeHL.png',
    pagePath: 'pages/index/index',
    text: '首页',
  },
  {
    iconPath: 'static/tabbar/example.png',
    selectedIconPath: 'static/tabbar/exampleHL.png',
    pagePath: 'pages/discover/index',
    text: '发现',
  },
  {
    iconPath: 'static/tabbar/scan.png',
    selectedIconPath: 'static/tabbar/scan.png',
    pagePath: 'pages/therapist/list',
    text: '预约',
  },
  {
    iconPath: 'static/tabbar/message.png',
    selectedIconPath: 'static/tabbar/messageHL.png',
    pagePath: 'pages/message/list',
    text: '消息',
  },
  {
    iconPath: 'static/tabbar/personal.png',
    selectedIconPath: 'static/tabbar/personalHL.png',
    pagePath: 'pages/me/me',
    text: '我的',
  },
]

// TabBar 权威定义：09 §2.4 + 心飞真机 5 项（首页/发现/预约/消息/我的）
export const customTabbarList: CustomTabBarItem[] = [
  {
    text: '首页',
    pagePath: 'pages/index/index',
    iconType: 'image',
    icon: '/static/proto/icons/i-36-muted.svg',
    iconActive: '/static/proto/icons/i-36-accent.svg',
  },
  {
    text: '发现',
    pagePath: 'pages/discover/index',
    iconType: 'image',
    icon: '/static/proto/icons/i-sparkle-muted.svg',
    iconActive: '/static/proto/icons/i-sparkle-accent.svg',
  },
  {
    text: '预约',
    // 鼓包项不参与 switchTab：点击走 handleClickBulge → 技师列表（原型预约入口）
    pagePath: 'pages/therapist/list',
    iconType: 'image',
    icon: '/static/proto/icons/i-sparkle-accent.svg',
    iconActive: '/static/proto/icons/i-sparkle-accent.svg',
    isBulge: true,
  },
  {
    text: '消息',
    pagePath: 'pages/message/list',
    iconType: 'image',
    icon: '/static/proto/icons/i-35-muted.svg',
    iconActive: '/static/proto/icons/i-35-accent.svg',
  },
  {
    text: '我的',
    pagePath: 'pages/me/me',
    iconType: 'image',
    icon: '/static/proto/icons/i-16-muted.svg',
    iconActive: '/static/proto/icons/i-16-accent.svg',
  },
]

/**
 * 是否启用 tabbar 缓存
 */
export const tabbarCacheEnable
  = [TABBAR_STRATEGY_MAP.NATIVE_TABBAR, TABBAR_STRATEGY_MAP.CUSTOM_TABBAR].includes(selectedTabbarStrategy)

/**
 * 是否启用自定义 tabbar
 */
export const customTabbarEnable = [TABBAR_STRATEGY_MAP.CUSTOM_TABBAR].includes(selectedTabbarStrategy)

/**
 * 是否需要隐藏原生 tabbar
 */
export const needHideNativeTabbar = selectedTabbarStrategy === TABBAR_STRATEGY_MAP.CUSTOM_TABBAR

const _tabbarList = customTabbarEnable ? customTabbarList.map(item => ({ text: item.text, pagePath: item.pagePath })) : nativeTabbarList
export const tabbarList = customTabbarEnable ? customTabbarList : nativeTabbarList

const _tabbar: TabBar = {
  custom: selectedTabbarStrategy === TABBAR_STRATEGY_MAP.CUSTOM_TABBAR,
  color: '#8A8A8A',
  selectedColor: '#0C6B50',
  backgroundColor: '#F8F8F8',
  borderStyle: 'black',
  height: '50px',
  fontSize: '10px',
  iconWidth: '24px',
  spacing: '3px',
  list: _tabbarList as unknown as TabBar['list'],
}

export const tabBar = tabbarCacheEnable ? _tabbar : {}
