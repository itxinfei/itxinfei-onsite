/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端隐私权利接口（08 §2.9 privacy · 19 §7 PIPL 六权利，O-65 M1 全六接口）。
 */
package com.itxinfei.onsite.modules.user.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.user.dto.AccountDeactivateResp;
import com.itxinfei.onsite.modules.user.dto.ConsentRevokeReq;
import com.itxinfei.onsite.modules.user.dto.ConsentStatusResp;
import com.itxinfei.onsite.modules.user.dto.DataExportResp;
import com.itxinfei.onsite.modules.user.dto.DataSummaryResp;
import com.itxinfei.onsite.modules.user.dto.DeleteDataResp;
import com.itxinfei.onsite.modules.user.dto.ProfileEditReq;
import com.itxinfei.onsite.modules.user.dto.ProfileEditResp;
import com.itxinfei.onsite.modules.user.service.UserPrivacyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端隐私权利接口（08 §2.9 privacy · 19 §7 PIPL 六权利，O-65 M1 全六接口）。
 *
 * <p>M1 先行：consent-revoke / delete-data / profile-edit-request（仅依赖 user 域）；
 * M1 后行（OrderStatsPort 端口反转就绪）：data-summary / data-export / account-deactivate。
 * 均需登录态（@SaCheckLogin）。
 *
 * @author itxinfei-onsite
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

    /** 查阅个人信息摘要（PIPL 查阅权，脱敏实名/手机+各类数据计数，08 §2.9 · 19 §7）。 */
    @GetMapping("/data-summary")
    @SaCheckLogin
    public R<DataSummaryResp> dataSummary() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userPrivacyService.dataSummary(userId));
    }

    /** 申请导出全量数据包（PIPL 数据可携权，ZIP 链接推送消息中心·24h 有效·限 7天/次，08 §2.9）。 */
    @PostMapping("/data-export")
    @SaCheckLogin
    public R<DataExportResp> dataExport() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userPrivacyService.dataExport(userId));
    }

    /** 申请注销账户（PIPL 注销权，校验无进行中订单/售后→14 天冷静期，期内登录即恢复，08 §2.9）。 */
    @PostMapping("/account-deactivate")
    @SaCheckLogin
    public R<AccountDeactivateResp> accountDeactivate() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userPrivacyService.accountDeactivate(userId));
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