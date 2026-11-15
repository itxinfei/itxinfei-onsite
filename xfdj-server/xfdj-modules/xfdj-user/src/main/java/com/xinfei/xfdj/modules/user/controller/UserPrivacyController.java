package com.xinfei.xfdj.modules.user.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.xinfei.xfdj.common.web.R;
import com.xinfei.xfdj.modules.user.dto.ConsentRevokeReq;
import com.xinfei.xfdj.modules.user.dto.ConsentStatusResp;
import com.xinfei.xfdj.modules.user.dto.DeleteDataResp;
import com.xinfei.xfdj.modules.user.dto.ProfileEditReq;
import com.xinfei.xfdj.modules.user.dto.ProfileEditResp;
import com.xinfei.xfdj.modules.user.service.UserPrivacyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端隐私权利接口（08 §2.9 privacy · 19 §7 PIPL 六权利，O-65 M1 先行三接口）。
 *
 * <p>M1 先行：consent-revoke / delete-data / profile-edit-request（仅依赖 user 域）；
 * 后行（待 OrderApi/IM api 就绪）：data-summary / data-export / account-deactivate。
 * 均需登录态（@SaCheckLogin）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Tag(name = "C 端隐私权利")
@RestController
@RequestMapping("/api/v1/user/privacy")
public class UserPrivacyController {

    private final UserPrivacyService userPrivacyService;

    public UserPrivacyController(UserPrivacyService userPrivacyService) {
        this.userPrivacyService = userPrivacyService;
    }

    /** 撤回同意（PIPL 撤回同意权，即时生效，08 §2.9）。 */
    @PutMapping("/consent-revoke")
    @SaCheckLogin
    public R<ConsentStatusResp> consentRevoke(@Valid @RequestBody ConsentRevokeReq req,
                                              HttpServletRequest request) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userPrivacyService.consentRevoke(userId, req, resolveIp(request)));
    }

    /** 删除个人数据（PIPL 删除权，08 §2.9）。scopes：1=浏览记录 2=地址 3=IM记录。 */
    @DeleteMapping("/delete-data")
    @SaCheckLogin
    public R<DeleteDataResp> deleteData(@RequestParam List<Integer> scopes) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userPrivacyService.deleteData(userId, scopes));
    }

    /** 提交资料更正请求（PIPL 更正权，人工审核 3 工作日，08 §2.9）。 */
    @PostMapping("/profile-edit-request")
    @SaCheckLogin
    public R<ProfileEditResp> profileEditRequest(@Valid @RequestBody ProfileEditReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userPrivacyService.profileEditRequest(userId, req));
    }

    /** 取客户端 IP（优先 X-Forwarded-For 首段，兜底 remoteAddr）。 */
    private String resolveIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}