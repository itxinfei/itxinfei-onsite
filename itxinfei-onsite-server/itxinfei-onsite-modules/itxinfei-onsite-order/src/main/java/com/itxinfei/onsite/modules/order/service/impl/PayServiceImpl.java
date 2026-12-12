/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：支付服务实现（08 §2.6 + §6.1，M1 Mock 通道终裁 05 §7）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.order.dto.MockPayResp;
import com.itxinfei.onsite.modules.order.dto.PayCallbackMockReq;
import com.itxinfei.onsite.modules.order.dto.PayStatusResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.service.PayService;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;

/**
 * 支付服务实现（08 §2.6 + §6.1，M1 Mock 通道终裁 05 §7）。
 *
 * <p>M1 走 MockPayChannel：mockPay 返回 Mock 收银台跳转参数，
 * 回调跳过验签，复用同一幂等/金额比对/状态推进代码路径（08 行 318）。
 * M2 切换真实微信收付通（15 §8），接口签名不变。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class PayServiceImpl implements PayService {

    private final OrderMapper orderMapper;
    private final OrderStateMachine stateMachine;

    public PayServiceImpl(OrderMapper orderMapper, OrderStateMachine stateMachine) {
        this.orderMapper = orderMapper;
        this.stateMachine = stateMachine;
    }

    @Override
    public MockPayResp mockPay(Long userId, String orderNo) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != OrderStatus.PAY_PENDING.getValue()) {
            throw new BusinessException(OrderErrorCode.DUPLICATE_PAY);
        }
        // M1：生成 Mock 支付流水号，返回 Mock 收银台跳转 URL
        String payNo = "MOCK-" + UUID.randomUUID().toString().replace("-", "");
        String payUrl = "/mock/pay?orderNo=" + orderNo + "&payNo=" + payNo
                + "&amount=" + order.getPayAmount();
        return new MockPayResp(payUrl, payNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onPayCallback(PayCallbackMockReq req) {
        // 1. 查单
        Order order = orderMapper.findByNo(req.orderNo());
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }

        // 2. 幂等：已非待支付状态，说明回调已处理过，直接返回（25 §2.1 行 100）
        if (order.getStatus() != OrderStatus.PAY_PENDING.getValue()) {
            return;
        }

        // 3. 金额比对（25 §3.2 onPaySuccess 校验：金额 == 订单金额）
        if (!req.amount().equals(order.getPayAmount())) {
            throw new ParamException("支付金额与订单金额不一致");
        }

        // 4. 抢占写入 payNo + payTime（WHERE status=0 做幂等抢占，并发安全）
        int rows = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, order.getId())
                .eq(Order::getStatus, OrderStatus.PAY_PENDING.getValue())
                .set(Order::getPayNo, req.payNo())
                .set(Order::getPayTime, LocalDateTime.now()));
        if (rows == 0) {
            // 并发冲突：其他线程已处理，幂等返回
            return;
        }

        // 5. 状态推进 0→1（由回调驱动，25 §2.1 行 100）
        stateMachine.fire(req.orderNo(), OrderEvent.PAY_SUCCESS, OperatorType.SYSTEM, null, null);
    }

    private static final DateTimeFormatter DATETIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public PayStatusResp getPayStatus(Long userId, String orderNo) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        // M1 简化：由订单状态推导支付态（status=0 待支付 → UNPAID，≥1 → PAID）；M2 接微信支付订单查询（15 §8）
        boolean paid = order.getStatus() != null && order.getStatus() > OrderStatus.PAY_PENDING.getValue();
        return new PayStatusResp(
                orderNo,
                paid ? "PAID" : "UNPAID",
                order.getPayTime() != null ? order.getPayTime().format(DATETIME_FMT) : null
        );
    }
}