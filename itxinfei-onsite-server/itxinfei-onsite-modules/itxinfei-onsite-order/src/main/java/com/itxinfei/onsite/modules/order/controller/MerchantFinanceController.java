/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端财务对账接口（08 §4.6）。
 */
package com.itxinfei.onsite.modules.order.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;
import com.itxinfei.onsite.modules.order.dto.MerchantFinanceEntryResp;
import com.itxinfei.onsite.modules.order.dto.MerchantFinanceSummaryResp;
import com.itxinfei.onsite.modules.order.dto.MerchantIncomeTrendResp;
import com.itxinfei.onsite.modules.order.dto.MerchantSettlementResp;
import com.itxinfei.onsite.modules.order.service.MerchantFinanceService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商户端财务对账接口（08 §4.6）。
 *
 * <p>商户多账号鉴权：{@code @SaCheckLogin(type = "merchant")}，
 * merchantId 从会话取，Service 层按归属隔离。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "商户端-财务对账")
@RestController
@RequestMapping("/api/v1/merchant/finance")
@RequiredArgsConstructor
@SaCheckLogin(type = "merchant")
public class MerchantFinanceController {

    private final MerchantFinanceService merchantFinanceService;

    /** 经营总览（08 §4.6）。 */
    @GetMapping("/summary")
    public R<MerchantFinanceSummaryResp> summary() {
        return R.ok(merchantFinanceService.summary(StpMerchantUtil.getMerchantId()));
    }

    /** 结算单列表（08 §4.6；split_record 投影）。 */
    @GetMapping("/settlements")
    public R<List<MerchantSettlementResp>> settlements() {
        return R.ok(merchantFinanceService.settlements(StpMerchantUtil.getMerchantId()));
    }

    /** 收支流水明细（08 §4.6）。 */
    @GetMapping("/entries")
    public R<List<MerchantFinanceEntryResp>> entries() {
        return R.ok(merchantFinanceService.entries(StpMerchantUtil.getMerchantId()));
    }

    /** 收入趋势（08 §4.6；按日聚合，默认近 7 天）。 */
    @GetMapping("/income-trend")
    public R<List<MerchantIncomeTrendResp>> incomeTrend(@RequestParam(required = false) Integer days) {
        return R.ok(merchantFinanceService.incomeTrend(StpMerchantUtil.getMerchantId(), days));
    }
}