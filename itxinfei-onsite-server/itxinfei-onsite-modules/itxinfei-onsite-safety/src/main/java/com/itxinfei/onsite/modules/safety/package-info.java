/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.safety 包声明
 */
/**
 * 安全域模块（O-64 第 68 批裁决：safety_event 归独立安全域）。
 *
 * <p>聚合 safety_event 单表（07 序号 63，V1 基线已落地），承载 C 端 sos-alert 族
 * 3 接口（08 §5.28）：一键报警（冷却 120s）/ 行程分享（间隔 300s）/ 当前进行中订单。
 * 跨模块依赖经 OrderApi / TicketApi / EmergencyContactApi 契约接口，
 * 禁止直注他域 Mapper（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@ApplicationModule
package com.itxinfei.onsite.modules.safety;

import org.springframework.modulith.ApplicationModule;
