/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端认证接口（08 §3.1）。
 */
package com.itxinfei.onsite.modules.therapist.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.therapist.dto.TherapistFaceVerifyReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistFaceVerifyResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistLoginReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistLoginResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistMiniLoginReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistSmsSendReq;
import com.itxinfei.onsite.modules.therapist.service.TherapistAuthService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 技师端认证接口（08 §3.1）。
 *
 * <p>免登录态（{@code SaTokenConfig} 全局拦截器排除 {@code /api/v1/therapist/auth/**}）：
 * sms-send / login / mini-login；face-verify 需技师登录态（回写本人 auth_face）。
 *
 * <p>M1 双主体：登录建立 {@code StpLogic("therapist")} 会话；商户代操作不在此登录
 * （见 {@code TherapistContext} 与 08 §3 章头口径）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "技师端-认证")
@RestController
@RequestMapping("/api/v1/therapist/auth")
@RequiredArgsConstructor
public class TherapistAuthController {

    private final TherapistAuthService therapistAuthService;

    /** 发送短信验证码（M1 Mock：存 Redis、日志模拟）。 */
    @PostMapping("/sms-send")
    public R<Void> smsSend(@Valid @RequestBody TherapistSmsSendReq req) {
        therapistAuthService.smsSend(req);
        return R.ok();
    }

    /** 手机号 + 验证码登录。 */
    @PostMapping("/login")
    public R<TherapistLoginResp> login(@Valid @RequestBody TherapistLoginReq req) {
        return R.ok(therapistAuthService.login(req));
    }

    /** 小程序微信一键登录（M1 Mock）。 */
    @PostMapping("/mini-login")
    public R<TherapistLoginResp> miniLogin(@Valid @RequestBody TherapistMiniLoginReq req) {
        return R.ok(therapistAuthService.miniLogin(req));
    }

    /** 人脸核身（需登录态，M1 Mock 二要素）。 */
    @PostMapping("/face-verify")
    @SaCheckLogin(type = "therapist")
    public R<TherapistFaceVerifyResp> faceVerify(@Valid @RequestBody TherapistFaceVerifyReq req) {
        return R.ok(therapistAuthService.faceVerify(req));
    }
}
