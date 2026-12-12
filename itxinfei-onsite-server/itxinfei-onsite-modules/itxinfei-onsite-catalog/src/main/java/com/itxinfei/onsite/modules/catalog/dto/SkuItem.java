/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：多时长 SKU 档位（08 §2.4 sku_list 元素 · G12）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

/**
 * 多时长 SKU 档位（08 §2.4 sku_list 元素 · G12）。
 *
 * <p>M1：service 表无 durations JSON 列（07 DDL 实测），从 duration_min/price 派生单档（isDefault=true）；
 * M2 加 durations 列后切多档（44 §11）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SkuItem(
        Integer dur,
        String price,
        String label,
        Boolean isDefault
) {
}