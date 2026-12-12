/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.catalog.api 包声明
 */
/**
 * Catalog 模块对外契约包（13 §16.1：api = 接口 + DTO）。
 *
 * <p>{@code @NamedInterface} 声明本包为模块命名接口，供 order 模块经
 * {@code CatalogApi} 访问；包内仅放接口与 DTO，禁止承载实体或实现（O-77）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@NamedInterface("CatalogApi")
package com.itxinfei.onsite.modules.catalog.api;

import org.springframework.modulith.NamedInterface;
