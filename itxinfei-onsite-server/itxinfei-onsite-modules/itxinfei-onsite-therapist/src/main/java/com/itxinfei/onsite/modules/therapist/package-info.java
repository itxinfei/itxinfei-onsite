/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.therapist 包声明
 */
/**
 * 技师模块（11 Week2；08 §3.2-§3.8 / §4.2）。
 *
 * <p>承载技师档案、排班、位置上报、入驻资质、IM 占位等技师域职能，
 * 并经 TherapistApi 向订单/工单模块提供契约（api=接口+DTO，O-77）。
 * 跨模块依赖经各域 Api 契约接口，禁止直注他域 Mapper（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@ApplicationModule
package com.itxinfei.onsite.modules.therapist;

import org.springframework.modulith.ApplicationModule;
