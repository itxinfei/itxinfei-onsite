/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端财务对账服务（08 §4.6：经营总览 / 结算单 / 收支流水 / 收入趋势）。
 */
package com.itxinfei.onsite.modules.order.service;

import java.util.List;

import com.itxinfei.onsite.modules.order.dto.MerchantFinanceEntryResp;
import com.itxinfei.onsite.modules.order.dto.MerchantFinanceSummaryResp;
import com.itxinfei.onsite.modules.order.dto.MerchantIncomeTrendResp;
import com.itxinfei.onsite.modules.order.dto.MerchantSettlementResp;

/**
 * 商户端财务对账服务（08 §4.6：经营总览 / 结算单 / 收支流水 / 收入趋势）。
 *
 * <p>数据源严格限定 07 已有表 order / order_item / split_record；
 * 07 全库无独立 settlement 表，结算单按 29 §5 T+1 分账视图投影 split_record（与运营端口径一致）。
 * 所有操作以 merchantId 隔离，跨商户数据不可见。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface MerchantFinanceService {

    /**
     * 经营总览（08 §4.6 GET /merchant/finance/summary）。
     *
     * @param merchantId 商户 ID
     * @return 收入/订单/结算聚合数据
     */
    MerchantFinanceSummaryResp summary(Long merchantId);

    /**
     * 结算单列表（08 §4.6 GET /merchant/finance/settlements；split_record 投影）。
     *
     * @param merchantId 商户 ID
     * @return 结算单列表（按创建时间倒序）
     */
    List<MerchantSettlementResp> settlements(Long merchantId);

    /**
     * 收支流水明细（08 §4.6 GET /merchant/finance/entries；M1 从 order 投影）。
     *
     * @param merchantId 商户 ID
     * @return 流水列表（按时间倒序）
     */
    List<MerchantFinanceEntryResp> entries(Long merchantId);

    /**
     * 收入趋势（08 §4.6 GET /merchant/finance/income-trend；按日聚合）。
     *
     * @param merchantId 商户 ID
     * @param days       统计天数（默认 7）
     * @return 趋势点列表（按日期升序）
     */
    List<MerchantIncomeTrendResp> incomeTrend(Long merchantId, Integer days);
}