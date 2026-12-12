/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户发布新服务请求（08 §4.3 POST /api/v1/merchant/service/create）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 商户发布新服务请求（08 §4.3 POST /api/v1/merchant/service/create）。
 *
 * <p>金额单位:分（10 §1）；images/tags 前端传数组，服务端序列化为 JSON / 逗号分隔存储。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantServiceCreateReq(

        /** 所属类目 ID。 */
        @NotNull Integer categoryId,

        /** 服务城市（可选，默认 0=全国）。 */
        Integer cityId,

        /** 项目名。 */
        @NotBlank @Size(max = 128) String name,

        /** 服务说明。 */
        @Size(max = 2000) String description,

        /** 封面图 URL。 */
        @Size(max = 512) String coverImage,

        /** 详情图集。 */
        List<@Size(max = 512) String> images,

        /** 时长（分钟）。 */
        @NotNull @Min(15) Integer durationMin,

        /** 价格（分）。 */
        @NotNull @Min(100) Long price,

        /** 原价（分，划线价；可选）。 */
        @Min(100) Long originalPrice,

        /** 出行费类型：0 免 / 1 按距离 / 2 固定（可选，默认 1）。 */
        @Min(0) Integer travelFeeType,

        /** 出行费规则 JSON（可选）。 */
        @Size(max = 256) String travelFeeRule,

        /** 标签。 */
        List<@Size(max = 32) String> tags
) {
}