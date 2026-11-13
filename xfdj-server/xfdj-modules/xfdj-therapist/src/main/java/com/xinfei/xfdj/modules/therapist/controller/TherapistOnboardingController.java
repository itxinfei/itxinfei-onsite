package com.xinfei.xfdj.modules.therapist.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.xinfei.xfdj.common.web.R;
import com.xinfei.xfdj.modules.therapist.dto.OnboardingStatusResp;
import com.xinfei.xfdj.modules.therapist.dto.OnboardingSubmitReq;
import com.xinfei.xfdj.modules.therapist.dto.OnboardingSubmitResp;
import com.xinfei.xfdj.modules.therapist.dto.QualificationUploadReq;
import com.xinfei.xfdj.modules.therapist.dto.QualificationUploadResp;
import com.xinfei.xfdj.modules.therapist.service.TherapistOnboardingService;
import com.xinfei.xfdj.modules.therapist.util.TherapistContext;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 技师入驻接口（08 §3.2）。
 *
 * <p>M1 过渡：技师端暂无 Sa-Token 鉴权，以请求头 X-Therapist-Id 标识身份。
 * 首次上传资质自动建草稿并在响应中返回 therapistId，前端保存后携带。
 * M2 接入 StpLogic("therapist") 后替换为会话取值。
 *
 * @author xfdj
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/therapist/onboarding")
@RequiredArgsConstructor
public class TherapistOnboardingController {

    private final TherapistOnboardingService onboardingService;

    /** 上传资质证件。 */
    @PostMapping("/qualification/{qualType}")
    public R<QualificationUploadResp> uploadQualification(
            @PathVariable Integer qualType,
            @Valid @RequestBody QualificationUploadReq req) {
        return R.ok(onboardingService.uploadQualification(TherapistContext.getTherapistIdOrNull(), qualType, req));
    }

    /** 提交入驻申请。 */
    @PostMapping("/submit")
    public R<OnboardingSubmitResp> submit(@Valid @RequestBody OnboardingSubmitReq req) {
        return R.ok(onboardingService.submit(TherapistContext.requireTherapistId(), req));
    }

    /** 查询入驻进度。 */
    @GetMapping("/status")
    public R<OnboardingStatusResp> status() {
        return R.ok(onboardingService.getStatus(TherapistContext.requireTherapistId()));
    }
}