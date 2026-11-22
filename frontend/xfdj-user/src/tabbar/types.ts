import type { TabBar } from '@uni-helper/vite-plugin-uni-pages'
import type { UserRole } from '@/api/types/login'
import type { RemoveLeadingSlashFromUnion } from '@/typings'

/**
 * tabbar 页路径类型：tabbar 页（SwitchTabOptions）+ 普通页（_LocationUrl）
 * 背景：vite-plugin-uni-pages 生成的 _LocationUrl 只含非 tabbar 页，
 * tabbar 页单独在 SwitchTabOptions；只引用 _LocationUrl 会导致 tabbar 配置全部报 TS2322/TS2820。
 */
export type TabbarPagePath = RemoveLeadingSlashFromUnion<_LocationUrl | SwitchTabOptions['url']>

/**
 * 原生 tabbar 的单个选项配置
 */
export type NativeTabBarItem = NonNullable<TabBar['list']>[number] & {
  pagePath: TabbarPagePath
}

/** badge 显示一个数字或 小红点（样式可以直接在 tabbar/index.vue 里面修改） */
export type CustomTabBarItemBadge = number | 'dot'

/** 自定义 tabbar 的单个选项配置 */
export interface CustomTabBarItem {
  text: string
  /**
   * tabbar 页路径，两种形态都收：
   * - 配置态（config.ts）写 pages.json 口径（无 '/' 前缀）
   * - 运行时（store.ts）归一为 '/' 开头后与路由比对
   */
  pagePath: TabbarPagePath | `/${TabbarPagePath}`
  /** 图标类型，不建议用 image 模式，因为需要配置 2 张图，更麻烦 */
  iconType: 'uiLib' | 'unocss' | 'iconfont' | 'image'
  /**
   * icon 的路径
   * - uiLib: wot-design-uni 图标的 icon prop
   * - unocss: unocss 图标的类名
   * - iconfont: iconfont 图标的类名
   * - image: 图片的路径
   */
  icon: string
  /** 只有在 image 模式下才需要，传递的是高亮的图片 */
  iconActive?: string
  /** badge 显示一个数字或 小红点 */
  badge?: CustomTabBarItemBadge
  /** 是否是中间的鼓包tabbarItem */
  isBulge?: boolean
  // roles 不写 → 所有用户都能看到；roles 写了 → 只有匹配角色可见
  roles?: UserRole[]
}
