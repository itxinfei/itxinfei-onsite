/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端财务管理接口（08 §5.7，5 端点；A6 追踪矩阵行）。
 */
package com.itxinfei.onsite.modules.order.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.AdminFinanceDashboardResp;
import com.itxinfei.onsite.modules.order.dto.AdminPaymentResp;
import com.itxinfei.onsite.modules.order.dto.AdminPlatformIncomeResp;
import com.itxinfei.onsite.modules.order.dto.AdminSplitResp;
import com.itxinfei.onsite.modules.order.service.AdminFinanceService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * 运营端财务管理接口（08 §5.7，5 端点；A6 追踪矩阵行）。
 *
 * <p>结算单（/settlements）按 29 §5 T+1 分账成功视图投影 split_record：
 * 07 全库无独立 settlement 表（AGENTS §3.2 禁发明表），该口径待用户裁决是否补表。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-财务管理")
@RestController
@RequestMapping("/api/v1/admin/finance")
@RequiredArgsConstructor
public class AdminFinanceController {

    private final AdminFinanceService adminFinanceService;

    /** 经营看板（40 §124 KPI 的本域可统计项，08 §5.7）。 */
    @GetMapping("/dashboard")
    @SaCheckLogin(type = "admin")
    public R<AdminFinanceDashboardResp> dashboard() {
        return R.ok(adminFinanceService.dashboard());
    }

    /** 支付流水（08 §5.7）。 */
    @GetMapping("/payments")
    @SaCheckLogin(type = "admin")
    public R<PageResult<AdminPaymentResp>> payments(@RequestParam(required = false) Integer payStatus,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminFinanceService.payments(payStatus, page, pageSize));
    }

    /** 分账记录（08 §5.7）。 */
    @GetMapping("/splits")
    @SaCheckLogin(type = "admin")
    public R<PageResult<AdminSplitResp>> splits(@RequestParam(required = false) Integer isSplitDone,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminFinanceService.splits(isSplitDone, page, pageSize));
    }

    /** 结算单（08 §5.7；29 §5 分账成功视图）。 */
    @GetMapping("/settlements")
    @SaCheckLogin(type = "admin")
    public R<PageResult<AdminSplitResp>> settlements(@RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminFinanceService.settlements(page, pageSize));
    }

    /** 平台收入报表（按日聚合，08 §5.7）。 */
    @GetMapping("/platform-income")
    @SaCheckLogin(type = "admin")
    public R<List<AdminPlatformIncomeResp>> platformIncome() {
        return R.ok(adminFinanceService.platformIncome());
    }
}
