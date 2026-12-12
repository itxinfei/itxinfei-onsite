/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：营业时间校验公共接口（08 §5.29 G7 common/merchant/business-hours-check）。
 */
package com.itxinfei.onsite.modules.merchant.controller;

import java.time.LocalTime;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.merchant.dto.MerchantBusinessHoursCheckResp;
import com.itxinfei.onsite.modules.merchant.service.MerchantBusinessHoursService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 营业时间校验公共接口（08 §5.29 G7）。
 *
 * <p>调用方：C 端下单前置 / 运营后台派单前置（08 §5.29）；公开接口无需登录态
 * （浏览/选服务阶段先于登录）。夜间标记 M1 恒关闭（night_config 待 07 修订落地，
 * 44 §4.1 ALTER 提案；冲突⑥ 裁决夜间默认放行）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "公共-营业时间校验")
@RestController
@RequestMapping("/api/v1/common/merchant")
public class CommonBusinessHoursController {

    private final MerchantBusinessHoursService merchantBusinessHoursService;

    public CommonBusinessHoursController(MerchantBusinessHoursService merchantBusinessHoursService) {
        this.merchantBusinessHoursService = merchantBusinessHoursService;
    }

    /** 营业时间校验（G7：商户ID + 当前时段 → 是否营业中；time 可空默认当前时间）。 */
    @GetMapping("/business-hours-check")
    public R<MerchantBusinessHoursCheckResp> businessHoursCheck(
            @RequestParam Long merchantId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime time) {
        return R.ok(merchantBusinessHoursService.check(merchantId, time));
    }
}
