/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端技师管理接口（08 §4.2）。
 */
package com.itxinfei.onsite.modules.therapist.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;
import com.itxinfei.onsite.modules.therapist.dto.MerchantTherapistResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistAuditReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistHireReq;
import com.itxinfei.onsite.modules.therapist.service.MerchantTherapistService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 商户端技师管理接口（08 §4.2）。
 *
 * <p>商户端鉴权：{@code @SaCheckLogin(type = "merchant")}，
 * merchantId 从会话取，Service 层按归属隔离（跨商户抛 30006）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/merchant/therapist")
@RequiredArgsConstructor
@SaCheckLogin(type = "merchant")
public class MerchantTherapistController {

    private final MerchantTherapistService merchantTherapistService;

    /** 商户名下技师列表。 */
    @GetMapping("/list")
    public R<List<MerchantTherapistResp>> list() {
        return R.ok(merchantTherapistService.listByMerchant(StpMerchantUtil.getMerchantId()));
    }

    /** 审核技师（通过=上岗 / 驳回=下线）。 */
    @PostMapping("/{id}/audit")
    public R<Void> audit(@PathVariable Long id, @Valid @RequestBody TherapistAuditReq req) {
        merchantTherapistService.audit(StpMerchantUtil.getMerchantId(), id, req);
        return R.ok();
    }

    /** 招募/绑定技师（按手机号找/建并绑定本商户，置待审核）。 */
    @PostMapping("/hire")
    public R<Void> hire(@Valid @RequestBody TherapistHireReq req) {
        merchantTherapistService.hire(StpMerchantUtil.getMerchantId(), req);
        return R.ok();
    }

    /** 解绑技师（归属校验后置空 merchantId + 下线）。 */
    @PostMapping("/{id}/fire")
    public R<Void> fire(@PathVariable Long id) {
        merchantTherapistService.fire(StpMerchantUtil.getMerchantId(), id);
        return R.ok();
    }

    /** 技师详情（归属校验，仅本商户可见）。 */
    @GetMapping("/{id}/detail")
    public R<MerchantTherapistResp> detail(@PathVariable Long id) {
        return R.ok(merchantTherapistService.detail(StpMerchantUtil.getMerchantId(), id));
    }
}