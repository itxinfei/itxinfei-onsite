/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.user.port 包声明
 */
/**
 * User 模块消费端口包（依赖倒置，O-65 PIPL 后行批次）。
 *
 * <p>消费方（user）定义端口接口，提供方（order 等上游模块）实现；
 * 解决 itxinfei-onsite-order → itxinfei-onsite-user 已有依赖方向下的反向调用需求（不可循环依赖）。
 * {@code @NamedInterface} 声明本包为模块命名接口，供 order 模块实现端口
 * （Modulith 结构门禁 OnsiteModulithTests.verify）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@NamedInterface("UserPorts")
package com.itxinfei.onsite.modules.user.port;

import org.springframework.modulith.NamedInterface;