/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端服务项目详情响应（08 §2.4 GET /api/v1/user/service/{id}）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.util.List;

/**
 * C 端服务项目详情响应（08 §2.4 GET /api/v1/user/service/{id}）。
 *
 * <p>含 sku_list 多时长档位（G12）；travelFeeRule 为 JSON 字符串透传
 * （实体侧 String 承载，M2 切 TypeHandler 后改为结构化对象）。
 * therapistCount / reviewRating M1 无聚合数据源，分别返回 0 / null，M2 接入统计后回填。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record UserServiceDetailResp(
        String id,
        String name,
        String description,
        Integer durationMin,
        String price,
        String originalPrice,
        Integer travelFeeType,
        String travelFeeRule,
        List<String> images,
        List<String> tags,
        Integer therapistCount,
        Double reviewRating,
        List<SkuItem> skuList
) {
}