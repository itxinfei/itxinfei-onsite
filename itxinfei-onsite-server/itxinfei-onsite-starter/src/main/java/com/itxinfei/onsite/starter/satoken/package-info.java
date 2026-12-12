/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.starter.satoken 包声明
 */
/**
 * Sa-Token 基础设施契约：多端登录态工具与全局拦截器装配。
 *
 * <p>暴露为 starter 模块命名接口：业务模块（order/catalog/ticket）经此取运营端登录态
 * （{@link com.itxinfei.onsite.starter.satoken.StpAdminUtil}），避免反向依赖 itxinfei-onsite-admin。
 */
@org.springframework.modulith.NamedInterface
package com.itxinfei.onsite.starter.satoken;
