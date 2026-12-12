/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.catalog 包声明
 */
/**
 * 服务目录与营销模块（11 Week3；08 §5.8 / §4.3）。
 *
 * <p>承载服务项目（service）、商户自定义项目与定价、优惠券模板/活动（marketing）
 * 等目录域职能，经 CatalogApi 向订单模块提供契约（O-77）。
 * 跨模块依赖经各域 Api 契约接口，禁止直注他域 Mapper（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@ApplicationModule
package com.itxinfei.onsite.modules.catalog;

import org.springframework.modulith.ApplicationModule;
