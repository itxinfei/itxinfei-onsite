/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.ticket 包声明
 */
/**
 * 工单与预警模块（11 Week4 任务 5-6）。
 *
 * <p>聚合 ticket 表，承载运营工单六态状态机（90-95，25 §8 / 01 §4.7）
 * 与商户后台预警中心（3 类告警规则实时计算）。
 * 跨模块依赖经 TherapistApi 契约接口，禁止直注他域 Mapper（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@ApplicationModule
package com.itxinfei.onsite.modules.ticket;

import org.springframework.modulith.ApplicationModule;