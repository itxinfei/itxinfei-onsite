/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.merchant.api 包声明
 */
/**
 * 商户域跨模块契约接口（MerchantApi）。
 *
 * <p>{@code @NamedInterface} 声明本包为模块命名接口，供 order 模块经
 * MerchantApi 取商户基础信息（G19 商户赋能代查，08 §5.29；O-77 跨模块经 Api 契约）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@NamedInterface("MerchantApi")
package com.itxinfei.onsite.modules.merchant.api;

import org.springframework.modulith.NamedInterface;
