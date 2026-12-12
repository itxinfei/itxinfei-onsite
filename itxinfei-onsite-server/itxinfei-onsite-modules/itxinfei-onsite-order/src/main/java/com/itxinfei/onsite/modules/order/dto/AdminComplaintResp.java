/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端投诉工单列表项响应（08 §5.9 GET /api/v1/admin/complaint/list）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 运营端投诉工单列表项响应（08 §5.9 GET /api/v1/admin/complaint/list）。
 *
 * <p>字段投影自 07 §2.7 `review_complaint` 表列；Long ID 出参 String（10 §2）。
 *
 * @param id                  投诉单 ID
 * @param orderId             订单 ID
 * @param userId              投诉用户 ID
 * @param againstType         被投诉方类型：1 技师 / 2 商户
 * @param againstId           被投诉方 ID
 * @param type                投诉类型：1 服务态度 / 2 价格争议 / 3 人身安全 / 4 财物纠纷 / 5 爽约
 * @param description         投诉描述
 * @param images              证据图片 JSON
 * @param status              状态：0 待处理 / 1 处理中 / 2 已处理 / 3 已关闭
 * @param afterSaleSubStatus  售后裁决子状态（25 §8：90-95）
 * @param handlerId           处理人 ID
 * @param handleResult        处理结果
 * @param handledAt           处理时间
 * @param createdAt           创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminComplaintResp(

        String id,

        String orderId,

        String userId,

        Integer againstType,

        String againstId,

        Integer type,

        String description,

        String images,

        Integer status,

        Integer afterSaleSubStatus,

        String handlerId,

        String handleResult,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime handledAt,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}
