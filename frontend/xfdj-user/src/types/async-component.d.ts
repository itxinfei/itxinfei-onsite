/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：http://192.168.20.131:3000/admin/xfdj.git
 * 描述：uni-app 异步组件类型声明空桩（tsconfig types 引用，脚手架本该存在）
 */

import type { DefineComponent } from 'vue'

/** 异步组件：按需懒加载的组件构造类型 */
export type AsyncComponent = DefineComponent<Record<string, never>, Record<string, never>, unknown>
