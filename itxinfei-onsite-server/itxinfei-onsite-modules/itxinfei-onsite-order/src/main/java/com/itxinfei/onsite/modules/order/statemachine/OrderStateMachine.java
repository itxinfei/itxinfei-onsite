/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单状态机（25 §5.1 核心校验模板 + §2.1 完整转换矩阵）。
 */
package com.itxinfei.onsite.modules.order.statemachine;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderStatusLog;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderStatusLogMapper;

/**
 * 订单状态机（25 §5.1 核心校验模板 + §2.1 完整转换矩阵）。
 *
 * <p>职责：查单 → 校验转换合法性 → CAS 更新 status → 写 order_status_log。
 * 事务边界由外层 Service 控制（本组件不加 @Transactional）。
 *
 * <p>转换矩阵全量注册（25 §2.1），Week4 落地支付/取消路径，
 * Week5+ 派单/履约/验收/分账路径直接复用本组件 fire 方法。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Component
public class OrderStateMachine {

    private final OrderMapper orderMapper;
    private final OrderStatusLogMapper logMapper;

    /** 转换矩阵：from → (event → to)，25 §2.1 行 98-142 全量注册。 */
    private static final Map<OrderStatus, Map<OrderEvent, OrderStatus>> TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        // ---- 0 待支付 ----
        register(OrderStatus.PAY_PENDING, OrderEvent.PAY_SUCCESS, OrderStatus.ASSIGN_PENDING);
        register(OrderStatus.PAY_PENDING, OrderEvent.USER_CANCEL, OrderStatus.CANCELED);
        register(OrderStatus.PAY_PENDING, OrderEvent.PAY_TIMEOUT, OrderStatus.CANCELED);

        // ---- 1 待接单 ----
        register(OrderStatus.ASSIGN_PENDING, OrderEvent.ASSIGN, OrderStatus.ASSIGNED);
        register(OrderStatus.ASSIGN_PENDING, OrderEvent.GRAB, OrderStatus.ASSIGNED);
        register(OrderStatus.ASSIGN_PENDING, OrderEvent.FORCE_ASSIGN, OrderStatus.ASSIGNED);
        register(OrderStatus.ASSIGN_PENDING, OrderEvent.MERCHANT_REJECT, OrderStatus.CANCELED);
        register(OrderStatus.ASSIGN_PENDING, OrderEvent.AUTO_CANCEL_TIMEOUT, OrderStatus.CANCELED);
        register(OrderStatus.ASSIGN_PENDING, OrderEvent.REASSIGN, OrderStatus.ASSIGN_PENDING);
        register(OrderStatus.ASSIGN_PENDING, OrderEvent.USER_CANCEL, OrderStatus.CANCELED);
        // 运营强制取消（08 §5.5；25 §2.1 行 107/438-440）
        register(OrderStatus.PAY_PENDING, OrderEvent.ADMIN_CANCEL, OrderStatus.CANCELED);
        register(OrderStatus.ASSIGN_PENDING, OrderEvent.ADMIN_CANCEL, OrderStatus.CANCELED);
        register(OrderStatus.ASSIGNED, OrderEvent.ADMIN_CANCEL, OrderStatus.CANCELED);

        // ---- 2 已派单 ----
        register(OrderStatus.ASSIGNED, OrderEvent.THERAPIST_ACCEPT, OrderStatus.ASSIGNED);
        register(OrderStatus.ASSIGNED, OrderEvent.THERAPIST_REJECT, OrderStatus.ASSIGN_PENDING);
        register(OrderStatus.ASSIGNED, OrderEvent.DEPART, OrderStatus.DEPARTED);
        register(OrderStatus.ASSIGNED, OrderEvent.REASSIGN, OrderStatus.ASSIGNED);
        register(OrderStatus.ASSIGNED, OrderEvent.USER_CANCEL, OrderStatus.CANCELED);

        // ---- 3 技师出发 ----
        register(OrderStatus.DEPARTED, OrderEvent.ARRIVE, OrderStatus.ARRIVED);
        register(OrderStatus.DEPARTED, OrderEvent.ARRIVE_TIMEOUT, OrderStatus.AFTER_SALE);

        // ---- 4 已到达 ----
        register(OrderStatus.ARRIVED, OrderEvent.START, OrderStatus.IN_SERVICE);

        // ---- 5 服务中 ----
        register(OrderStatus.IN_SERVICE, OrderEvent.COMPLETE, OrderStatus.CONFIRM_PENDING);
        register(OrderStatus.IN_SERVICE, OrderEvent.EXTEND, OrderStatus.IN_SERVICE);
        register(OrderStatus.IN_SERVICE, OrderEvent.EXTEND_CONFIRM, OrderStatus.IN_SERVICE);
        register(OrderStatus.IN_SERVICE, OrderEvent.FORCE_STOP, OrderStatus.AFTER_SALE);

        // ---- 6 待用户确认（G9） ----
        register(OrderStatus.CONFIRM_PENDING, OrderEvent.CONFIRM_START, OrderStatus.CONFIRM_PENDING);
        register(OrderStatus.CONFIRM_PENDING, OrderEvent.CONFIRM_END, OrderStatus.COMPLETED);
        register(OrderStatus.CONFIRM_PENDING, OrderEvent.CONFIRM_TIMEOUT, OrderStatus.COMPLETED);
        register(OrderStatus.CONFIRM_PENDING, OrderEvent.CONFIRM_COMPLETE, OrderStatus.CONFIRM_PENDING);
        register(OrderStatus.CONFIRM_PENDING, OrderEvent.REFUND_APPLY, OrderStatus.AFTER_SALE);
        register(OrderStatus.CONFIRM_PENDING, OrderEvent.FORCE_STOP, OrderStatus.AFTER_SALE);

        // ---- 7 已完成 ----
        register(OrderStatus.COMPLETED, OrderEvent.REVIEW, OrderStatus.COMPLETED);
        register(OrderStatus.COMPLETED, OrderEvent.AUTO_REVIEW_TIMEOUT, OrderStatus.COMPLETED);
        register(OrderStatus.COMPLETED, OrderEvent.TRIGGER_SETTLE, OrderStatus.SPLIT_PENDING);
        register(OrderStatus.COMPLETED, OrderEvent.REFUND_APPLY, OrderStatus.AFTER_SALE);

        // ---- 8 待分账 ----
        register(OrderStatus.SPLIT_PENDING, OrderEvent.SPLIT_SUCCESS, OrderStatus.SPLIT_DONE);
        register(OrderStatus.SPLIT_PENDING, OrderEvent.REFUND_APPLY, OrderStatus.AFTER_SALE);

        // ---- 9 售后中 ----
        register(OrderStatus.AFTER_SALE, OrderEvent.APPROVE_REFUND, OrderStatus.REFUNDING);
        register(OrderStatus.AFTER_SALE, OrderEvent.REJECT_REFUND, OrderStatus.COMPLETED);
        register(OrderStatus.AFTER_SALE, OrderEvent.PARTIAL_REFUND_SETTLE, OrderStatus.SPLIT_PENDING);
        register(OrderStatus.AFTER_SALE, OrderEvent.REASSIGN_AFTER_COMPLAINT, OrderStatus.ASSIGNED);

        // ---- 10 退款中 ----
        register(OrderStatus.REFUNDING, OrderEvent.REFUND_CALLBACK, OrderStatus.REFUNDED);

        // ---- 13 已分账（售后冲正） ----
        register(OrderStatus.SPLIT_DONE, OrderEvent.COMPLAINT_ROLLBACK, OrderStatus.AFTER_SALE);

        // 11 已退款 / 12 已取消：终态，无出边
    }

    private static void register(OrderStatus from, OrderEvent event, OrderStatus to) {
        TRANSITIONS.computeIfAbsent(from, k -> new EnumMap<>(OrderEvent.class)).put(event, to);
    }

    public OrderStateMachine(OrderMapper orderMapper, OrderStatusLogMapper logMapper) {
        this.orderMapper = orderMapper;
        this.logMapper = logMapper;
    }

    /**
     * 查询转换矩阵：当前状态 + 事件 → 目标状态。
     *
     * @return 目标状态；未注册返回 null（调用方抛 20007）
     */
    public OrderStatus next(OrderStatus current, OrderEvent event) {
        Map<OrderEvent, OrderStatus> eventMap = TRANSITIONS.get(current);
        return eventMap == null ? null : eventMap.get(event);
    }

    /**
     * 触发状态转换（25 §5.1 五步模板）。
     *
     * <p>查单 → 校验转换 → CAS 更新 → 写日志；事务由外层 Service 控制。
     * 业务级校验（金额比对/权限匹配等）由调用方在 fire 前自行完成。
     *
     * @param orderNo     订单编号
     * @param event       转换事件
     * @param operatorType 操作方类型
     * @param operatorId  操作方 ID（系统操作传 null）
     * @param reason      原因/备注（可空）
     * @return 更新后的订单实体（status 已迁移）
     * @throws OrderErrorCode#ORDER_NOT_FOUND 订单不存在
     * @throws OrderErrorCode#ORDER_STATUS_INVALID 状态不允许该操作（含 CAS 冲突）
     */
    public Order fire(String orderNo, OrderEvent event, OperatorType operatorType,
                      Long operatorId, String reason) {
        // 1. 查单
        Order order = orderMapper.findByNo(orderNo);
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }

        // 2. 取当前状态 + 校验转换合法性
        OrderStatus current = OrderStatus.of(order.getStatus());
        OrderStatus next = next(current, event);
        if (next == null) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID,
                    "订单当前状态[" + current.getLabel() + "]不允许操作[" + event.getLogName() + "]");
        }

        // 3. CAS 更新（WHERE status = 期望当前值，冲突返回 0）
        int rows = orderMapper.casUpdateStatus(order.getId(), current.getValue(), next.getValue());
        if (rows != 1) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID,
                    "订单状态已变更，请刷新后重试");
        }

        // 4. 写状态变更日志（必留痕）
        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(order.getId());
        log.setFromStatus(current.getValue());
        log.setToStatus(next.getValue());
        log.setEvent(event.getLogName());
        log.setOperatorType(operatorType.getValue());
        log.setOperatorId(operatorId);
        log.setReason(reason);
        logMapper.insert(log);

        // 5. 回写实体 status 供调用方使用
        order.setStatus(next.getValue());
        return order;
    }
}