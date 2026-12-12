/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师收入接口（08 §3.7）。
 */
package com.itxinfei.onsite.modules.order.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.IncomeEntryResp;
import com.itxinfei.onsite.modules.order.dto.IncomeSummaryResp;
import com.itxinfei.onsite.modules.order.service.TherapistIncomeService;
import com.itxinfei.onsite.starter.satoken.TherapistContext;

/**
 * 技师收入接口（08 §3.7）。
 *
 * <p>放 itxinfei-onsite-order 模块：收入数据源为 order 表。只读流水展示，无提现接口（05 §1.3）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/therapist/income")
public class TherapistIncomeController {

    private final TherapistIncomeService incomeService;
    private final TherapistContext therapistContext;

    public TherapistIncomeController(TherapistIncomeService incomeService, TherapistContext therapistContext) {
        this.incomeService = incomeService;
        this.therapistContext = therapistContext;
    }

    /** 收入概览（本月/累计/待结算，08 §3.7）。 */
    @GetMapping("/summary")
    public R<IncomeSummaryResp> summary() {
        long therapistId = therapistContext.requireTherapistId();
        return R.ok(incomeService.getSummary(therapistId));
    }

    /** 收支明细流水（分页，08 §3.7）。 */
    @GetMapping("/entries")
    public R<PageResult<IncomeEntryResp>> entries(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        long therapistId = therapistContext.requireTherapistId();
        return R.ok(incomeService.getEntries(therapistId, page, pageSize));
    }
}