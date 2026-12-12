/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单核心服务（08 §2.5 C 端订单接口）。
 */
package com.itxinfei.onsite.modules.order.service;

import java.util.List;

import com.itxinfei.onsite.modules.order.dto.OrderCalcReq;
import com.itxinfei.onsite.modules.order.dto.OrderCalcResp;
import com.itxinfei.onsite.modules.order.dto.OrderCancelReq;
import com.itxinfei.onsite.modules.order.dto.OrderCreateReq;
import com.itxinfei.onsite.modules.order.dto.OrderCreateResp;
import com.itxinfei.onsite.modules.order.dto.OrderDetailResp;
import com.itxinfei.onsite.modules.order.dto.OrderListResp;
import com.itxinfei.onsite.modules.order.dto.RefundApplyReq;
import com.itxinfei.onsite.modules.order.dto.RefundApplyResp;
import com.itxinfei.onsite.modules.order.dto.UrgeResp;

/**
 * 订单核心服务（08 §2.5 C 端订单接口）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface OrderService {

    /**
     * 费用试算（不下单）。
     *
     * @param userId 当前用户 ID
     * @param req    试算入参
     * @return 金额明细（amount/travelFee/discountAmount/payAmount）
     */
    OrderCalcResp calc(Long userId, OrderCalcReq req);

    /**
     * 创建订单（status=0 待支付）。
     *
     * @param userId 当前用户 ID
     * @param req    创建入参
     * @return 订单编号+金额+支付截止时间
     */
    OrderCreateResp create(Long userId, OrderCreateReq req);

    /**
     * 订单详情（校验用户归属，越权防护）。
     *
     * @param userId  当前用户 ID
     * @param orderNo 订单编号
     * @return 详情视图
     */
    OrderDetailResp detail(Long userId, String orderNo);

    /**
     * 我的订单列表（按状态筛选，可选）。
     *
     * @param userId 当前用户 ID
     * @param status 状态值（可空=全部）
     * @return 列表项
     */
    List<OrderListResp> list(Long userId, Integer status);

    /**
     * 取消订单（0/1/2 → 12，按退款窗口校验）。
     *
     * @param userId  当前用户 ID
     * @param orderNo 订单编号
     * @param req     取消原因
     * @return 可退金额（分，String）
     */
    String cancel(Long userId, String orderNo, OrderCancelReq req);

    /**
     * 催单（C 端，08 §2.7；零状态迁移，仅 Redis 频控留痕 + 通知）。
     *
     * <p>状态域：status ∈ [1 待接单, 3 技师出发]；频控 1 次/5min（SETNX TTL 300s）。
     *
     * @param userId  当前用户 ID
     * @param orderNo 订单编号
     * @return 累计催单次数 + 距下次可催秒数
     */
    UrgeResp urge(Long userId, String orderNo);

    /**
     * 退款申请（08 §2.5；6/7/8 → 9 售后中，写 order_refund 申请单）。
     *
     * <p>状态机 fire REFUND_APPLY（25 §2.1）；退款审核 9→10→11 随 M2（45 矩阵 C9 行）。
     *
     * @param userId  当前用户 ID
     * @param orderNo 订单编号
     * @param req     退款原因
     * @return 退款单号 + 金额试算 + 申请状态
     */
    RefundApplyResp refundApply(Long userId, String orderNo, RefundApplyReq req);
}