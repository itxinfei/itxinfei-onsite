/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：追评请求（08 §2.8 `POST /api/v1/user/review/{id}/reply`，请求体文档未给，M1 自定义）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 追评请求（08 §2.8 `POST /api/v1/user/review/{id}/reply`，请求体文档未给，M1 自定义）。
 *
 * <p>M1 简化：C 端追评复用 review.reply 列（原注释"商户/技师回复"，07 §2.7），
 * M2 拆独立 follow_up 列或商户回复/用户追评分列。
 *
 * @param content 追评内容
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ReviewReplyReq(

        @NotBlank @Size(max = 1024) String content
) {
}