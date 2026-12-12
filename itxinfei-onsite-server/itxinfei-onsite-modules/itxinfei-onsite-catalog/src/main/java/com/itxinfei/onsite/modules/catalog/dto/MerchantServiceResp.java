/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端服务项目列表项响应（08 §4.3 GET /api/v1/merchant/service/list）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商户端服务项目列表项响应（08 §4.3 GET /api/v1/merchant/service/list）。
 *
 * <p>含全部状态（上架/下架），不含已删除（status=0）。
 * ID 转 String（AGENTS §3.8）；金额出参 String（10 §1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantServiceResp(
        String id,
        Integer categoryId,
        Integer cityId,
        String name,
        String description,
        String coverImage,
        List<String> images,
        Integer durationMin,
        String price,
        String originalPrice,
        Integer travelFeeType,
        String travelFeeRule,
        List<String> tags,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}