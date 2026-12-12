/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.admin.api 包声明
 */
/**
 * 系统管理域跨模块契约接口（AuditLogApi）。
 *
 * <p>{@code @NamedInterface} 声明本包为模块命名接口，供 merchant / therapist 等模块
 * 经 AuditLogApi 做审计留痕（B11 合同 draft/sign、B12 资质豁免，08 §5.30/§5.4；
 * O-77 跨模块经 Api 契约，AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@NamedInterface("AuditLogApi")
package com.itxinfei.onsite.modules.admin.api;

import org.springframework.modulith.NamedInterface;
