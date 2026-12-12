/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师入驻接口（08 §3.2）。
 */
package com.itxinfei.onsite.modules.therapist.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.therapist.dto.OnboardingStatusResp;
import com.itxinfei.onsite.modules.therapist.dto.OnboardingSubmitReq;
import com.itxinfei.onsite.modules.therapist.dto.OnboardingSubmitResp;
import com.itxinfei.onsite.modules.therapist.dto.QualificationUploadReq;
import com.itxinfei.onsite.modules.therapist.dto.QualificationUploadResp;
import com.itxinfei.onsite.modules.therapist.service.TherapistOnboardingService;
import com.itxinfei.onsite.starter.satoken.TherapistContext;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 技师入驻接口（08 §3.2）。
 *
 * <p>鉴权：入驻首步上传资质时技师记录尚不存在，该接口在全局拦截器中免登录态
 * （允许匿名建草稿，残余风险见 45 §8 O-78 登记）；submit / status 须登录，
 * 经 {@link TherapistContext} 取身份（技师本人或商户代操作，08 §3 双主体）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/therapist/onboarding")
@RequiredArgsConstructor
public class TherapistOnboardingController {

    private final TherapistOnboardingService onboardingService;
    private final TherapistContext therapistContext;

    /** 上传资质证件（08 §3.2 POST /onboarding/quality/{qualType}）。 */
    @PostMapping("/quality/{qualType}")
    public R<QualificationUploadResp> uploadQualification(
            @PathVariable Integer qualType,
            @Valid @RequestBody QualificationUploadReq req) {
        return R.ok(onboardingService.uploadQualification(therapistContext.getTherapistIdOrNull(), qualType, req));
    }

    /** 提交入驻申请。 */
    @PostMapping("/submit")
    public R<OnboardingSubmitResp> submit(@Valid @RequestBody OnboardingSubmitReq req) {
        return R.ok(onboardingService.submit(therapistContext.requireTherapistId(), req));
    }

    /** 查询入驻进度。 */
    @GetMapping("/status")
    public R<OnboardingStatusResp> status() {
        return R.ok(onboardingService.getStatus(therapistContext.requireTherapistId()));
    }
}