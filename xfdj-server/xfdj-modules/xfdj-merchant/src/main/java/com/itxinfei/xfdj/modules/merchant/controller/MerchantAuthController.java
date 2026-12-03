/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：商户认证接口（08 §4.1）。
 */
package com.itxinfei.xfdj.modules.merchant.controller;

import com.itxinfei.xfdj.common.web.R;
import com.itxinfei.xfdj.modules.merchant.dto.MerchantLoginReq;
import com.itxinfei.xfdj.modules.merchant.dto.MerchantLoginResp;
import com.itxinfei.xfdj.modules.merchant.dto.MerchantRegisterReq;
import com.itxinfei.xfdj.modules.merchant.dto.MerchantRegisterResp;
import com.itxinfei.xfdj.modules.merchant.service.MerchantAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商户认证接口（08 §4.1）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/merchant/auth")
@RequiredArgsConstructor
public class MerchantAuthController {

    private final MerchantAuthService authService;

    /** 商户入驻申请（无需登录）。 */
    @PostMapping("/register")
    public R<MerchantRegisterResp> register(@Valid @RequestBody MerchantRegisterReq req) {
        return R.ok(authService.register(req));
    }

    /** 商户子账号登录（无需登录）。 */
    @PostMapping("/login")
    public R<MerchantLoginResp> login(@Valid @RequestBody MerchantLoginReq req) {
        return R.ok(authService.login(req));
    }
}