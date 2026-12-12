/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：流失明细项（08 §5.29 G19 第 2 组 customer-retention）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 流失明细项（08 §5.29 G19 第 2 组：导出流失明细，M1 随响应返回）。
 *
 * <p>不含姓名/手机号等 PII（19 数据分级），运营侧按 userId 检索。
 *
 * @param userId             用户 ID
 * @param lastOrderNo        最近支付订单号
 * @param lastOrderDate      最近支付日期（yyyy-MM-dd）
 * @param daysSinceLastOrder 距最近支付天数
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record CustomerRetentionItem(
        String userId,
        String lastOrderNo,
        String lastOrderDate,
        Integer daysSinceLastOrder
) {
}
