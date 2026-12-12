/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.admin 包声明
 */
/**
 * 运营后台模块（11 M1；08 §5.1-§5.11）。
 *
 * <p>S1 地基：RBAC 登录鉴权（sys_user / sys_role / sys_permission / sys_user_role /
 * sys_role_permission）+ 系统管理（sys_dict / audit_log）。后续分片叠加业务运营职能。
 * 跨模块依赖经各域 Api 契约接口，禁止直注他域 Mapper（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@ApplicationModule
package com.itxinfei.onsite.modules.admin;

import org.springframework.modulith.ApplicationModule;