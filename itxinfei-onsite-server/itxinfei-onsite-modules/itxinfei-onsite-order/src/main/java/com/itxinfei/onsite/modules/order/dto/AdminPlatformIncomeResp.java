/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端平台收入报表行（08 §5.7 GET /api/v1/admin/finance/platform-income）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 运营端平台收入报表行（08 §5.7 GET /api/v1/admin/finance/platform-income）。
 *
 * <p>按日聚合 07 §2.5 `split_record` 列；金额分制出参 String（10 §1）。
 *
 * @param statDate        统计日期（yyyy-MM-dd）
 * @param platformAmount  当日平台所得（分，String）
 * @param merchantAmount  当日商户所得（分，String）
 * @param therapistAmount 当日技师所得（分，String）
 * @param orderCount      当日分账订单数
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminPlatformIncomeResp(

        String statDate,

        String platformAmount,

        String merchantAmount,

        String therapistAmount,

        long orderCount
) {
}
