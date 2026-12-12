/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户信息接口（08 §4.7）。
 */
package com.itxinfei.onsite.modules.merchant.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.merchant.dto.MerchantInfoResp;
import com.itxinfei.onsite.modules.merchant.dto.MerchantInfoUpdateReq;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;
import com.itxinfei.onsite.modules.merchant.service.MerchantInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商户信息接口（08 §4.7）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/merchant/info")
@RequiredArgsConstructor
@SaCheckLogin(type = "merchant")
public class MerchantInfoController {

    private final MerchantInfoService infoService;

    /** 查看本商户信息。 */
    @GetMapping
    public R<MerchantInfoResp> get() {
        return R.ok(infoService.get(StpMerchantUtil.getMerchantId()));
    }

    /** 编辑本商户信息。 */
    @PutMapping
    public R<Void> update(@Valid @RequestBody MerchantInfoUpdateReq req) {
        infoService.update(StpMerchantUtil.getMerchantId(), req);
        return R.ok();
    }
}