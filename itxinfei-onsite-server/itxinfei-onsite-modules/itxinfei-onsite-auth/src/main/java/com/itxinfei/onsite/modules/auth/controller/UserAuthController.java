/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端认证接口（08 §2.1）。
 */
package com.itxinfei.onsite.modules.auth.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.auth.dto.LoginReq;
import com.itxinfei.onsite.modules.auth.dto.LoginResp;
import com.itxinfei.onsite.modules.auth.dto.MobileLoginReq;
import com.itxinfei.onsite.modules.auth.dto.RealNameReq;
import com.itxinfei.onsite.modules.auth.dto.RealNameResp;
import com.itxinfei.onsite.modules.auth.dto.SmsSendReq;
import com.itxinfei.onsite.modules.auth.dto.WechatBindReq;
import com.itxinfei.onsite.modules.auth.service.UserAuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端认证接口（08 §2.1）。
 *
 * <p>Controller 薄：参数校验 + 调 Service + 组装返回，业务逻辑全在 Service（java 规范分层）。
 * 登录类接口（mini-login / sms-send / mobile-login）免登录；绑定/实名/登出需登录态（@SaCheckLogin）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端认证")
@RestController
@RequestMapping("/api/v1/user/auth")
public class UserAuthController {

    private final UserAuthService userAuthService;

    public UserAuthController(UserAuthService userAuthService) {
        this.userAuthService = userAuthService;
    }

    /** 小程序微信一键登录（M1 Mock）。 */
    @PostMapping("/mini-login")
    public R<LoginResp> miniLogin(@Valid @RequestBody LoginReq req) {
        return R.ok(userAuthService.miniLogin(req));
    }

    /** 发送短信验证码（M1 Mock：存 Redis、日志模拟）。 */
    @PostMapping("/sms-send")
    public R<Void> smsSend(@Valid @RequestBody SmsSendReq req) {
        userAuthService.smsSend(req);
        return R.ok();
    }

    /** 手机号 + 验证码登录。 */
    @PostMapping("/mobile-login")
    public R<LoginResp> mobileLogin(@Valid @RequestBody MobileLoginReq req) {
        return R.ok(userAuthService.mobileLogin(req));
    }

    /** 微信授权绑定（需登录态）。 */
    @PostMapping("/wechat-bind")
    @SaCheckLogin
    public R<Void> wechatBind(@Valid @RequestBody WechatBindReq req) {
        userAuthService.wechatBind(req);
        return R.ok();
    }

    /** 实名认证（需登录态，M1 Mock 二要素）。 */
    @PostMapping("/real-name")
    @SaCheckLogin
    public R<RealNameResp> realName(@Valid @RequestBody RealNameReq req) {
        return R.ok(userAuthService.realName(req));
    }

    /** 退出登录（需登录态，Sa-Token 踢下线）。 */
    @PostMapping("/logout")
    @SaCheckLogin
    public R<Void> logout() {
        userAuthService.logout();
        return R.ok();
    }
}
