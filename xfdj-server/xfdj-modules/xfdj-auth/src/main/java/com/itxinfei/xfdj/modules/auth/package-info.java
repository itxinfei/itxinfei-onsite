/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：com.itxinfei.xfdj.modules.auth 包声明
 */
/**
 * 认证与登录态模块（11 Week1；08 §2.1 / §3.1 / §4.1 / §5.1）。
 *
 * <p>承载 C 端 / 商户 / 技师 / 运营四端认证与账号生命周期（注册、登录、退出、
 * 密码与资料），下沉 StpXxxUtil 多账号体系（starter/satoken）。
 * 跨模块依赖经 UserApi 契约接口，禁止直注他域 Mapper（AGENTS §6.1）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@ApplicationModule
package com.itxinfei.xfdj.modules.auth;

import org.springframework.modulith.ApplicationModule;
