/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师资料管理接口（08 §3.8）。
 */
package com.itxinfei.onsite.modules.therapist.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.therapist.dto.ServiceBindReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistProfileResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistProfileUpdateReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistServiceResp;
import com.itxinfei.onsite.modules.therapist.service.TherapistProfileService;
import com.itxinfei.onsite.modules.therapist.service.TherapistServiceBindService;
import com.itxinfei.onsite.starter.satoken.TherapistContext;

import jakarta.validation.Valid;

/**
 * 技师资料管理接口（08 §3.8）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/therapist")
public class TherapistProfileController {

    private final TherapistProfileService profileService;
    private final TherapistServiceBindService bindService;
    private final TherapistContext therapistContext;

    public TherapistProfileController(TherapistProfileService profileService,
                                      TherapistServiceBindService bindService,
                                      TherapistContext therapistContext) {
        this.profileService = profileService;
        this.bindService = bindService;
        this.therapistContext = therapistContext;
    }

    /** 我的资料（08 §3.8）。 */
    @GetMapping("/profile")
    public R<TherapistProfileResp> getProfile() {
        long therapistId = therapistContext.requireTherapistId();
        return R.ok(profileService.getProfile(therapistId));
    }

    /** 修改资料——服务半径/简介/专长标签（08 §3.8）。 */
    @PutMapping("/profile")
    public R<Void> updateProfile(@Valid @RequestBody TherapistProfileUpdateReq req) {
        long therapistId = therapistContext.requireTherapistId();
        profileService.updateProfile(therapistId, req);
        return R.ok();
    }

    /** 我的服务项目（08 §3.8）。 */
    @GetMapping("/services")
    public R<List<TherapistServiceResp>> listServices() {
        long therapistId = therapistContext.requireTherapistId();
        return R.ok(bindService.listBound(therapistId));
    }

    /** 绑定服务项目（08 §3.8）。 */
    @PostMapping("/services/bind")
    public R<Void> bindService(@Valid @RequestBody ServiceBindReq req) {
        long therapistId = therapistContext.requireTherapistId();
        bindService.bind(therapistId, req);
        return R.ok();
    }
}