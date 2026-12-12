/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：老客流失预警响应（08 §5.29 G19 第 2 组 customer-retention）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 老客流失预警响应（08 §5.29 G19 第 2 组：30 天未下单老客数 + 90 天流失率 + 召回 ROI + 流失明细）。
 *
 * <p>M1 = 运营后台数据看板代查（商户自助视图 = M2）。口径：老客基数 = 近 90 天有已支付订单
 * （payTime 非空）的去重用户；流失风险 = 老客中最近支付落在 30-90 天前区间；
 * recallRoi M1 为 null（无召回执行数据，M2 随召回链路补）；流失明细直接随响应返回
 * （上限 100 条，文件导出 = M2）。userId/订单号出参 String，不含手机号等 PII（19 数据分级）。
 *
 * @param merchantId          商户 ID
 * @param existingCustomerCount 老客基数（近 90 天）
 * @param churnRiskCount      流失风险老客数（30 天未下单）
 * @param churnRate90d        90 天流失率 = 风险数/基数（无老客为 0）
 * @param recallRoi           召回 ROI（M1 恒 null）
 * @param details             流失明细（最近支付时间降序，上限 100）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record CustomerRetentionResp(
        String merchantId,
        Integer existingCustomerCount,
        Integer churnRiskCount,
        BigDecimal churnRate90d,
        BigDecimal recallRoi,
        List<CustomerRetentionItem> details
) {
}
