/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：http://192.168.20.131:3000/admin/xfdj.git
 * 描述：uni-app 异步导入类型声明空桩（tsconfig types 引用，脚手架本该存在）
 */

/** 异步导入：动态 import 返回的模块类型 */
export type AsyncImport<T = unknown> = Promise<T>
