/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.user 包声明
 */
/**
 * C 端用户模块（11 Week1；08 §2.2 / §2.7 / §5.27）。
 *
 * <p>承载用户资料、收货地址、收藏、消息通知、浏览足迹等 C 端账户域职能，
 * 经 UserApi 向认证/订单模块提供契约（O-77）。
 * 跨模块依赖经各域 Api 契约接口，禁止直注他域 Mapper（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@ApplicationModule
package com.itxinfei.onsite.modules.user;

import org.springframework.modulith.ApplicationModule;
