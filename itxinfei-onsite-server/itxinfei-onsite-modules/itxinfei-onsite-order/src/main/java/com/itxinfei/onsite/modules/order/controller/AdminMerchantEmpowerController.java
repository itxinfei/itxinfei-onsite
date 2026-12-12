/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户赋能接口（08 §5.29 G19 四组，M1 运营后台代查）。
 */
package com.itxinfei.onsite.modules.order.controller;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.BusinessReportResp;
import com.itxinfei.onsite.modules.order.dto.CustomerRetentionResp;
import com.itxinfei.onsite.modules.order.dto.MerchantScheduleConfigResp;
import com.itxinfei.onsite.modules.order.dto.PricingSuggestReq;
import com.itxinfei.onsite.modules.order.dto.PricingSuggestResp;
import com.itxinfei.onsite.modules.order.service.AdminMerchantEmpowerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckLogin;
import lombok.RequiredArgsConstructor;

/**
 * 运营端商户赋能接口（08 §5.29 G19：schedule-config / customer-retention /
 * pricing-suggest / business-report）。
 *
 * <p>第 7 批冲突⑨裁决：路径/方法以 08 契约为唯一权威（/admin 前缀 + POST pricing-suggest +
 * 绩效并入 schedule-config）；M1 = 运营后台数据看板代查，商户自助视图 = M2。
 * admin 登录态由 /api/v1/admin 前缀拦截器 + 注解双保险。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-商户赋能")
@RestController
@RequestMapping("/api/v1/admin/merchant")
@RequiredArgsConstructor
public class AdminMerchantEmpowerController {

    private final AdminMerchantEmpowerService adminMerchantEmpowerService;

    /** 商户排班/绩效数据（G19 第 1 组：出勤率/绩效/准时率/投诉率，period=day|week|month 默认 month）。 */
    @GetMapping("/{merchantId}/schedule-config")
    @SaCheckLogin(type = "admin")
    public R<MerchantScheduleConfigResp> scheduleConfig(@PathVariable String merchantId,
                                                        @RequestParam(required = false, defaultValue = "month") String period) {
        return R.ok(adminMerchantEmpowerService.scheduleConfig(Long.valueOf(merchantId), period));
    }

    /** 老客流失预警（G19 第 2 组：30 天未下单老客数 + 90 天流失率 + 流失明细）。 */
    @GetMapping("/{merchantId}/customer-retention")
    @SaCheckLogin(type = "admin")
    public R<CustomerRetentionResp> customerRetention(@PathVariable String merchantId) {
        return R.ok(adminMerchantEmpowerService.customerRetention(Long.valueOf(merchantId)));
    }

    /** 定价建议（G19 第 3 组：区域均价/自身评分/供需比 → 建议区间；采纳更新价格 = M2）。 */
    @PostMapping("/{merchantId}/pricing-suggest")
    @SaCheckLogin(type = "admin")
    public R<PricingSuggestResp> pricingSuggest(@PathVariable String merchantId,
                                                @RequestBody(required = false) PricingSuggestReq req) {
        return R.ok(adminMerchantEmpowerService.pricingSuggest(Long.valueOf(merchantId), req));
    }

    /** 商户经营报告（G19 第 4 组：GMV/客单价/投诉率/评分趋势；M1 JSON 数据，PDF 导出 = M2）。 */
    @GetMapping("/{merchantId}/business-report")
    @SaCheckLogin(type = "admin")
    public R<BusinessReportResp> businessReport(@PathVariable String merchantId,
                                                @RequestParam(required = false, defaultValue = "30") Integer days) {
        return R.ok(adminMerchantEmpowerService.businessReport(Long.valueOf(merchantId), days));
    }
}
