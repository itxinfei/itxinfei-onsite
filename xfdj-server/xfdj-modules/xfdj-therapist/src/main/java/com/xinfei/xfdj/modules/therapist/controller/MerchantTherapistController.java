package com.xinfei.xfdj.modules.therapist.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.xinfei.xfdj.common.web.R;
import com.xinfei.xfdj.modules.merchant.satoken.StpMerchantUtil;
import com.xinfei.xfdj.modules.therapist.dto.MerchantTherapistResp;
import com.xinfei.xfdj.modules.therapist.dto.TherapistAuditReq;
import com.xinfei.xfdj.modules.therapist.service.MerchantTherapistService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 商户端技师管理接口（08 §4.2）。
 *
 * <p>商户端鉴权：{@code @SaCheckLogin(type = "merchant")}，
 * merchantId 从会话取，Service 层按归属隔离（跨商户抛 30006）。
 *
 * @author xfdj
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
}