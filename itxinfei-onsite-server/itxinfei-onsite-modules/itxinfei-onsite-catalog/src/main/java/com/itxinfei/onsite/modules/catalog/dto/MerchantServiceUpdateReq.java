/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户修改服务/上下架请求（08 §4.3 PUT /api/v1/merchant/service/{id}）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;

/**
 * 商户修改服务/上下架请求（08 §4.3 PUT /api/v1/merchant/service/{id}）。
 *
 * <p>全字段可选（非空更新）；status 单独传值控制上下架：
 * 1 上架 / 2 下架。删除走 DELETE 接口（软删 status=0）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantServiceUpdateReq(

        /** 所属类目 ID。 */
        Integer categoryId,

        /** 服务城市。 */
        Integer cityId,

        /** 项目名。 */
        @Size(max = 128) String name,

        /** 服务说明。 */
        @Size(max = 2000) String description,

        /** 封面图 URL。 */
        @Size(max = 512) String coverImage,

        /** 详情图集。 */
        List<@Size(max = 512) String> images,

        /** 时长（分钟）。 */
        @Min(15) Integer durationMin,

        /** 价格（分）。 */
        @Min(100) Long price,

        /** 原价（分，划线价）。 */
        @Min(100) Long originalPrice,

        /** 出行费类型：0 免 / 1 按距离 / 2 固定。 */
        @Min(0) @Max(2) Integer travelFeeType,

        /** 出行费规则 JSON。 */
        @Size(max = 256) String travelFeeRule,

        /** 标签。 */
        List<@Size(max = 32) String> tags,

        /** 状态：1 上架 / 2 下架（同接口复用上下架）。 */
        @Min(1) @Max(2) Integer status
) {
}