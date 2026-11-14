/**
 * Catalog 模块对外契约包（13 §16.1：api = 接口 + DTO）。
 *
 * <p>{@code @NamedInterface} 声明本包为模块命名接口，供 order 模块经
 * {@code CatalogApi} 访问；包内仅放接口与 DTO，禁止承载实体或实现（O-77）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@NamedInterface("CatalogApi")
package com.xinfei.xfdj.modules.catalog.api;

import org.springframework.modulith.NamedInterface;
