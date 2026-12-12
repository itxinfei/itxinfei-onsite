/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端投诉处理请求（08 §5.9 POST /api/v1/admin/complaint/{id}/handle）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 运营端投诉处理请求（08 §5.9 POST /api/v1/admin/complaint/{id}/handle）。
 *
 * <p>字段投影自 07 §2.7 `review_complaint` 可写列：
 * status（1 处理中 / 2 已处理 / 3 已关闭，列注释已注册枚举）+ handle_result。
 * 25 §8 六态工单流转属 itxinfei-onsite-ticket 域，本模块不跨域写入（AGENTS §6.1）。
 *
 * @param status       目标状态：1 处理中 / 2 已处理 / 3 已关闭
 * @param handleResult 处理结果
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ComplaintHandleReq(

        @NotNull(message = "目标状态不能为空")
        @Min(value = 1, message = "状态仅支持 1 处理中 / 2 已处理 / 3 已关闭")
        @Max(value = 3, message = "状态仅支持 1 处理中 / 2 已处理 / 3 已关闭")
        Integer status,

        String handleResult
) {
}
