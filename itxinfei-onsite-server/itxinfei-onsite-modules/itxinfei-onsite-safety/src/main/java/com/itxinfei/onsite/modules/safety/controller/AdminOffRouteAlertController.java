/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端安全巡检接口（08 §5.29 G21 off-route-alert）。
 */
package com.itxinfei.onsite.modules.safety.controller;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.safety.dto.OffRouteAlertResp;
import com.itxinfei.onsite.modules.safety.service.OffRouteAlertService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckLogin;

/**
 * 运营端安全巡检接口（08 §5.29 G21）。
 *
 * <p>偏离路线预警：常态由 5 分钟定时任务（OffRouteAlertJob）触发，
 * 本端点供运营手动巡检；admin 登录态由 /api/v1/admin 前缀拦截器 + 注解双保险。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-安全巡检")
@RestController
@RequestMapping("/api/v1/admin/safety")
public class AdminOffRouteAlertController {

    private final OffRouteAlertService offRouteAlertService;

    public AdminOffRouteAlertController(OffRouteAlertService offRouteAlertService) {
        this.offRouteAlertService = offRouteAlertService;
    }

    /** 偏离路线预警处理（G21：服务期订单偏离 > 阈值 → safety_event + P1 工单）。 */
    @PostMapping("/off-route-alert")
    @SaCheckLogin(type = "admin")
    public R<OffRouteAlertResp> offRouteAlert() {
        return R.ok(offRouteAlertService.scanAndAlert());
    }
}
