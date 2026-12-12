/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端安全中心接口（08 §5.28 user/safety sos-alert 族 3 接口）。
 */
package com.itxinfei.onsite.modules.safety.controller;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.safety.dto.CurrentTripResp;
import com.itxinfei.onsite.modules.safety.dto.ShareTripReq;
import com.itxinfei.onsite.modules.safety.dto.ShareTripResp;
import com.itxinfei.onsite.modules.safety.dto.SosAlertReq;
import com.itxinfei.onsite.modules.safety.dto.SosAlertResp;
import com.itxinfei.onsite.modules.safety.service.SafetyService;
import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端安全中心接口（08 §5.28 user/safety sos-alert 族 3 接口，O-64 M1 分批）。
 *
 * <p>Controller 薄：取登录态 + 调 Service（跨模块一律经 OrderApi/TicketApi/EmergencyContactApi，
 * AGENTS §6.1）。C 端不在 RBAC 权限点体系内，本族无 {@code safety:*} 权限点映射
 * （08 §5.28 C 端注：同 §2 其余 user 接口）。
 *
 * <p>分流口径（08 §5.28）：状态 6+ 报警走安全/客服工单链路，不调本族；
 * 报警状态域 status∈[2,5] 唯一（05 ⑰ 不扩）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C端-安全中心")
@RestController
@RequestMapping("/api/v1/user/safety")
public class UserSafetyController {

    private final SafetyService safetyService;

    public UserSafetyController(SafetyService safetyService) {
        this.safetyService = safetyService;
    }

    /** 一键报警（校验 status∈[2,5] + 冷却 120s → 流程①-⑤，08 §5.28）。 */
    @PostMapping("/sos-alert")
    @SaCheckLogin
    public R<SosAlertResp> sosAlert(@RequestBody(required = false) SosAlertReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(safetyService.sosAlert(userId, req));
    }

    /** 行程分享（当前订单推默认联系人：姓名+ETA+实时位置，间隔 300s，08 §5.28）。 */
    @PostMapping("/share-trip")
    @SaCheckLogin
    public R<ShareTripResp> shareTrip(@RequestBody(required = false) ShareTripReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(safetyService.shareTrip(userId, req));
    }

    /** 获取当前进行中订单（行程分享面板用，无进行中订单 data=null，08 §5.28）。 */
    @GetMapping("/current-trip")
    @SaCheckLogin
    public R<CurrentTripResp> currentTrip() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(safetyService.currentTrip(userId));
    }
}
