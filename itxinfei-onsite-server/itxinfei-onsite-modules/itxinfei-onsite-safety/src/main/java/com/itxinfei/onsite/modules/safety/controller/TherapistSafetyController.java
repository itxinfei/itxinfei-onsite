/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端安全中心接口（08 §5.28 therapist/safety sos-alert 族 3 接口 · O-115）。
 */
package com.itxinfei.onsite.modules.safety.controller;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.safety.dto.CurrentTripResp;
import com.itxinfei.onsite.modules.safety.dto.ShareTripReq;
import com.itxinfei.onsite.modules.safety.dto.ShareTripResp;
import com.itxinfei.onsite.modules.safety.dto.SosAlertReq;
import com.itxinfei.onsite.modules.safety.dto.SosAlertResp;
import com.itxinfei.onsite.modules.safety.service.TherapistSafetyService;
import com.itxinfei.onsite.starter.satoken.TherapistContext;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 技师端安全中心接口（08 §5.28 therapist/safety sos-alert 族 3 接口，O-115 第 210 批关闭）。
 *
 * <p>Controller 薄：取登录态 + 调 Service（跨模块一律经 OrderApi/TicketApi/
 * TherapistEmergencyContactApi，AGENTS §6.1）；与 C 端 {@link UserSafetyController} 同构。
 *
 * <p><b>权限口径</b>：08 §5.28 行注权限映射 safety:sos / safety:share，但第 209 批用户裁决
 * 「技师端仅校登录态、RBAC 权限码暂不挂（留 M2）」——故本类不加 {@code @SaCheckPermission}；
 * 全局拦截器已对 {@code /api/v1/therapist/**} 做双主体登录态兜底（08 §3），
 * 身份经 {@link TherapistContext#requireTherapistId()} 从会话取（O-78）。
 *
 * <p>分流口径：状态 6+ 报警走安全/客服工单链路，不调本族；报警状态域 status∈[2,5] 唯一（05 ⑰ 不扩）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "技师端-安全中心")
@RestController
@RequestMapping("/api/v1/therapist/safety")
public class TherapistSafetyController {

    private final TherapistSafetyService therapistSafetyService;
    private final TherapistContext therapistContext;

    public TherapistSafetyController(TherapistSafetyService therapistSafetyService,
                                     TherapistContext therapistContext) {
        this.therapistSafetyService = therapistSafetyService;
        this.therapistContext = therapistContext;
    }

    /** 一键报警（校验 status∈[2,5] + 冷却 120s → 流程①-⑤，08 §5.28）。 */
    @PostMapping("/sos-alert")
    public R<SosAlertResp> sosAlert(@RequestBody(required = false) SosAlertReq req) {
        return R.ok(therapistSafetyService.sosAlert(therapistContext.requireTherapistId(), req));
    }

    /** 行程分享（当前订单推默认联系人：技师姓名+ETA+实时位置，间隔 300s，08 §5.28）。 */
    @PostMapping("/share-trip")
    public R<ShareTripResp> shareTrip(@RequestBody(required = false) ShareTripReq req) {
        return R.ok(therapistSafetyService.shareTrip(therapistContext.requireTherapistId(), req));
    }

    /** 获取当前进行中订单（行程分享面板用，无进行中订单 data=null，08 §5.28）。 */
    @GetMapping("/current-trip")
    public R<CurrentTripResp> currentTrip() {
        return R.ok(therapistSafetyService.currentTrip(therapistContext.requireTherapistId()));
    }
}
