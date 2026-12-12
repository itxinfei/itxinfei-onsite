/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：类目树节点响应（08 §2.2 GET /api/v1/user/home/categories）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.util.List;

/**
 * 类目树节点响应（08 §2.2 GET /api/v1/user/home/categories）。
 *
 * <p>两级树：一级节点 children 为二级列表，二级节点 children 为空。
 * ID 转 String（AGENTS §3.8）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record CategoryNodeResp(
        String id,
        String name,
        String icon,
        Integer sortOrder,
        List<CategoryNodeResp> children
) {
}