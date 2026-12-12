/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户名下技师列表项（08 §4.2 GET /api/v1/merchant/therapist/list）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 商户名下技师列表项（08 §4.2 GET /api/v1/merchant/therapist/list）。
 *
 * <p>仅返回 merchant_id = 当前商户的技师，Service 层按 merchantId 过滤。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "商户名下技师列表项")
public record MerchantTherapistResp(
        @JsonSerialize(using = ToStringSerializer.class)
        @Schema(description = "技师 ID")
        Long id,

        @Schema(description = "技师姓名")
        String name,

        @Schema(description = "联系电话")
        String mobile,

        @Schema(description = "入驻状态：0 待审核 / 1 上岗 / 2 休息 / 3 下线 / 4 冻结")
        Integer status,

        @Schema(description = "在线状态：0 离线 / 1 空闲 / 2 服务中 / 3 忙碌")
        Integer onlineStatus,

        @Schema(description = "技师等级：1 初级 / 2 中级 / 3 高级 / 4 专家")
        Integer level,

        @Schema(description = "累计完成单数")
        @JsonSerialize(using = ToStringSerializer.class)
        Long totalOrders,

        @Schema(description = "综合评分（保留 1 位）")
        String rating,

        @Schema(description = "入驻时间")
        String createdAt
) {
}