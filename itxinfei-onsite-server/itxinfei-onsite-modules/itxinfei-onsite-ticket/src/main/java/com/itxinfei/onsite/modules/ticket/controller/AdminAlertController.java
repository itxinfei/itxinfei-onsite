/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端预警中心接口（11 Week4 任务 5：3 类告警规则实时看板）。
 */
package com.itxinfei.onsite.modules.ticket.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.ticket.dto.AlertItemResp;
import com.itxinfei.onsite.modules.ticket.service.AlertService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营端预警中心接口（11 Week4 任务 5：3 类告警规则实时看板）。
 *
 * <p>M1 查询型看板（不持久化，07 无告警表）；PagerDuty 对接 M2。
 *
 * <p><b>契约状态</b>：已补录 08 v1.25 §5.4「运营预警中心」（原未收录，45 §8 O-82 已关闭）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-预警中心")
@RestController
@RequestMapping("/api/v1/admin/alerts")
public class AdminAlertController {

    private final AlertService alertService;

    public AdminAlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    /** 预警看板：实时计算 3 类告警规则（需 cs:dashboard 权限）。 */
    @GetMapping
    @SaCheckLogin(type = "admin")
    @SaCheckPermission("cs:dashboard")
    public R<List<AlertItemResp>> list() {
        return R.ok(alertService.listAlerts());
    }
}