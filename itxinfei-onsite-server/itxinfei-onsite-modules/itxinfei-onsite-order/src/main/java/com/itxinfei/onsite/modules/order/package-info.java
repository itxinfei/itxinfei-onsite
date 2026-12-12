/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.order 包声明
 */
/**
 * 订单核心流模块（11 Week4）。
 *
 * <p>聚合 order / order_item / order_status_log / order_track 四表，
 * 承载费用试算、创建订单、Mock 支付、14 态状态流转（25 状态机矩阵）。
 * 跨模块依赖经 CatalogApi / UserApi 契约接口，禁止直注他域 Mapper（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@ApplicationModule
package com.itxinfei.onsite.modules.order;

import org.springframework.modulith.ApplicationModule;