/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端服务项目列表项响应（08 §2.4 GET /api/v1/user/service/list）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.util.List;

/**
 * C 端服务项目列表项响应（08 §2.4 GET /api/v1/user/service/list）。
 *
 * <p>仅上架项目（status=1）。ID 转 String（AGENTS §3.8）；
 * 金额单位:分，BIGINT 出参序列化为 String（10 §1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record UserServiceItemResp(
        String id,
        String name,
        String coverImage,
        Integer durationMin,
        String price,
        String originalPrice,
        List<String> tags
) {
}