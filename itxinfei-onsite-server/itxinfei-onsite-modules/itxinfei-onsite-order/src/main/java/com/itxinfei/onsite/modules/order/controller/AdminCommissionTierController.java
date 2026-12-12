/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端阶梯抽佣档位接口（08 §5.4 commission-tier/{id}）。
 */
package com.itxinfei.onsite.modules.order.controller;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.CommissionTierResp;
import com.itxinfei.onsite.modules.order.dto.CommissionTierUpdateReq;
import com.itxinfei.onsite.modules.order.service.AdminCommissionTierService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckLogin;
import lombok.RequiredArgsConstructor;

/**
 * 运营端阶梯抽佣档位接口（08 §5.4 补充：PUT /api/v1/admin/commission-tier/{id}）。
 *
 * <p>07 commission_tier_rule 三档 50/45/40；v1.5 替代旧 merchant/{id}/rate
 * （07 无商户扁平费率列）。调整仅影响后续签约快照（08 §5.30 不可变原则）。
 * admin 登录态由 /api/v1/admin 前缀拦截器 + 注解双保险。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-阶梯抽佣档位")
@RestController
@RequestMapping("/api/v1/admin/commission-tier")
@RequiredArgsConstructor
public class AdminCommissionTierController {

    private final AdminCommissionTierService adminCommissionTierService;

    /** 调整阶梯抽佣档位（08 §5.4：platform_rate (0,1]，status 可空不变）。 */
    @PutMapping("/{id}")
    @SaCheckLogin(type = "admin")
    public R<CommissionTierResp> updateTier(@PathVariable String id,
                                            @RequestBody CommissionTierUpdateReq req) {
        return R.ok(adminCommissionTierService.updateTier(Long.valueOf(id), req));
    }
}
