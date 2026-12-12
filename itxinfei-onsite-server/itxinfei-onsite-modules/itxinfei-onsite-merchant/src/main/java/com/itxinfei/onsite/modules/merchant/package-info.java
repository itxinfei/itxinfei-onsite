/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.merchant 包声明
 */
/**
 * 商户模块（11 Week2；08 §4.1-§4.3）。
 *
 * <p>承载商户账号、门店信息、资质与入驻审核、子账号授权等商户域职能。
 * 跨模块依赖经各域 Api 契约接口，禁止直注他域 Mapper（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@ApplicationModule
package com.itxinfei.onsite.modules.merchant;

import org.springframework.modulith.ApplicationModule;
