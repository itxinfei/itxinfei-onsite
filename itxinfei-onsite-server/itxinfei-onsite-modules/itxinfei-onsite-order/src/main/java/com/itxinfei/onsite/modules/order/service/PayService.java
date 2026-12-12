/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：支付服务（08 §2.6 支付 + §6.1 回调，M1 Mock 通道）。
 */
package com.itxinfei.onsite.modules.order.service;

import com.itxinfei.onsite.modules.order.dto.MockPayReq;
import com.itxinfei.onsite.modules.order.dto.MockPayResp;
import com.itxinfei.onsite.modules.order.dto.PayCallbackMockReq;
import com.itxinfei.onsite.modules.order.dto.PayStatusResp;

/**
 * 支付服务（08 §2.6 支付 + §6.1 回调，M1 Mock 通道）。
 *
 * <p>M2 切换真实微信收付通（15 §8），接口签名不变，实现内部替换通道。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface PayService {

    /**
     * Mock 支付下单（校验订单状态 0，生成 Mock 支付流水号）。
     *
     * @param userId  当前用户 ID
     * @param orderNo 订单编号
     * @return Mock 收银台跳转参数
     */
    MockPayResp mockPay(Long userId, String orderNo);

    /**
     * Mock 支付回调（幂等处理 + 金额比对 + 0→1 状态推进）。
     *
     * <p>重复回调幂等返回；金额不一致抛异常（25 §2.1 行 100）。
     *
     * @param req 回调入参
     */
    void onPayCallback(PayCallbackMockReq req);

    /**
     * 查询支付状态（08 §2.6 GET /api/v1/user/pay/status）。
     *
     * <p>M1 简化：由订单状态推导（status=0 → UNPAID，status≥1 → PAID）；
     * M2 接微信支付订单查询（15 §8）。
     *
     * @param userId  当前用户 ID（越权校验）
     * @param orderNo 订单编号
     * @return 支付状态出参
     */
    PayStatusResp getPayStatus(Long userId, String orderNo);
}