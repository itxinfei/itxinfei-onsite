/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端技师资质预警接口（08 §5.4 B12 expiring/exempt）。
 */
package com.itxinfei.onsite.modules.therapist.controller;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExemptReq;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExemptResp;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExpiringResp;
import com.itxinfei.onsite.modules.therapist.service.QualificationAlertService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckLogin;
import lombok.RequiredArgsConstructor;

/**
 * 运营端技师资质预警接口（08 §5.4 B12：到期预警队列 + 临时豁免）。
 *
 * <p>每日 06:00 扫描（QualificationExpiryJob）：健康证过期自动下线 + 预警；
 * 豁免期内跳过下线（最长 7 天、一次性、audit_log 留痕）。
 * admin 登录态由 /api/v1/admin 前缀拦截器 + 注解双保险。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-技师资质预警")
@RestController
@RequestMapping("/api/v1/admin/qualification")
@RequiredArgsConstructor
public class AdminQualificationController {

    private final QualificationAlertService qualificationAlertService;

    /** 技师资质到期预警队列（B12：30/15/7/3/0 五档，剩余天数升序；audit_status=1 前置）。 */
    @GetMapping("/expiring")
    @SaCheckLogin(type = "admin")
    public R<QualificationExpiringResp> expiring(@RequestParam(required = false) Integer qualType,
                                                 @RequestParam(required = false) String therapistName,
                                                 @RequestParam(required = false) Integer cityId) {
        return R.ok(qualificationAlertService.expiring(qualType, therapistName, cityId));
    }

    /** 临时豁免技师资质到期下线（B12：最长 7 天 · 一次性 · audit_log 留痕）。 */
    @PostMapping("/exempt")
    @SaCheckLogin(type = "admin")
    public R<QualificationExemptResp> exempt(@RequestBody QualificationExemptReq req) {
        return R.ok(qualificationAlertService.exempt(req));
    }
}
