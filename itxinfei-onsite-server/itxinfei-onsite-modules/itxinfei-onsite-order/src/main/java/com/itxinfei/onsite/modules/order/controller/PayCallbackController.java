/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：支付回调接口（08 §6.1，M1 Mock 模式）。
 */
package com.itxinfei.onsite.modules.order.controller;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.PayCallbackMockReq;
import com.itxinfei.onsite.modules.order.service.PayService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 支付回调接口（08 §6.1，M1 Mock 模式）。
 *
 * <p>M1 跳过验签，接收 Mock 回调入参，复用同一幂等/金额比对/状态推进代码路径
 * （08 行 318 Mock 通道终裁）。M2 切换为标准微信支付回调格式（15 §8）。
 * 回调接口无需登录态（外部系统调用）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "公共-支付回调")
@RestController
@RequestMapping("/api/v1/common/callback")
public class PayCallbackController {

    private final PayService payService;

    public PayCallbackController(PayService payService) {
        this.payService = payService;
    }

    /**
     * Mock 支付异步回调（M1）。
     * M2 替换为标准微信支付回调格式（验签 + 解密 + 幂等）。
     */
    @PostMapping("/wechat-pay")
    public R<Void> wechatPayMock(@Valid @RequestBody PayCallbackMockReq req) {
        payService.onPayCallback(req);
        return R.ok();
    }
}