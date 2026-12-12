/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端支付接口（08 §2.6）。
 */
package com.itxinfei.onsite.modules.order.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.MockPayReq;
import com.itxinfei.onsite.modules.order.dto.MockPayResp;
import com.itxinfei.onsite.modules.order.dto.PayStatusResp;
import com.itxinfei.onsite.modules.order.service.PayService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.validation.Valid;

/**
 * C 端支付接口（08 §2.6）。
 *
 * <p>分工（08 行 316）：§2.5 POST /user/order/{orderNo}/pay 为业务入口，
 * 本 Controller 为通道下单 + 状态查询；订单 0→1 状态迁移由 §6.1 回调驱动。
 *
 * <p>M1 Mock 通道（05 §7 终裁）：wechat-jsapi 返回 Mock 收银台跳转参数；
 * M2 切换真实微信 JSAPI 下单，接口签名不变（15 §8）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/user/pay")
public class UserPayController {

    private final PayService payService;

    public UserPayController(PayService payService) {
        this.payService = payService;
    }

    /**
     * 微信支付 JSAPI 统一下单（08 §2.6，M1 Mock 通道）。
     *
     * <p>M1 复用 mockPay（校验订单归属 + 状态 0 + 生成 Mock 收银台参数）；
     * M2 替换为真实微信 JSAPI 下单换取 prepay 参数。
     */
    @SaCheckLogin
    @PostMapping("/wechat-jsapi")
    public R<MockPayResp> wechatJsapi(@Valid @RequestBody MockPayReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(payService.mockPay(userId, req.orderNo()));
    }

    /** 查询支付状态（08 §2.6，M1 由订单状态推导）。 */
    @SaCheckLogin
    @GetMapping("/status")
    public R<PayStatusResp> status(@RequestParam String orderNo) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(payService.getPayStatus(userId, orderNo));
    }
}