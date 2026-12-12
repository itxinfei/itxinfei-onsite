/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端订单监控服务实现（08 §5.6）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.AdminDispatchStatsResp;
import com.itxinfei.onsite.modules.order.dto.AdminFullTrackResp;
import com.itxinfei.onsite.modules.order.dto.AdminOrderCancelReq;
import com.itxinfei.onsite.modules.order.dto.AdminOrderListResp;
import com.itxinfei.onsite.modules.order.dto.AdminOrderPoolResp;
import com.itxinfei.onsite.modules.order.dto.AdminRefundResp;
import com.itxinfei.onsite.modules.order.dto.GpsTrailPoint;
import com.itxinfei.onsite.modules.order.dto.GpsTrailResp;
import com.itxinfei.onsite.modules.order.dto.OrderDetailResp;
import com.itxinfei.onsite.modules.order.dto.RefundAuditReq;
import com.itxinfei.onsite.modules.order.dto.TrackPointResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderItem;
import com.itxinfei.onsite.modules.order.entity.OrderRefund;
import com.itxinfei.onsite.modules.order.entity.OrderStatusLog;
import com.itxinfei.onsite.modules.order.entity.OrderTrack;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.AdminOpsErrorCode;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderItemMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderRefundMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderStatusLogMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderTrackMapper;
import com.itxinfei.onsite.modules.order.service.AdminOrderMonitorService;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;

import lombok.RequiredArgsConstructor;

/**
 * 运营端订单监控服务实现（08 §5.6）。
 *
 * <p>只读接口按 07 表列投影（金额分制 String、Long ID String）；
 * 退款审核经 OrderStateMachine.fire 完成状态迁移与留痕，事务边界在本层。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class AdminOrderMonitorServiceImpl implements AdminOrderMonitorService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderTrackMapper orderTrackMapper;
    private final OrderStatusLogMapper orderStatusLogMapper;
    private final OrderRefundMapper orderRefundMapper;
    private final OrderStateMachine orderStateMachine;
    private final ObjectMapper objectMapper;

    @Override
    public PageResult<AdminOrderListResp> list(Integer status, String keyword, int page, int pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(status != null, Order::getStatus, status);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Order::getOrderNo, keyword).or().like(Order::getUserName, keyword));
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        Page<Order> result = orderMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<AdminOrderListResp> list = result.getRecords().stream()
                .map(o -> new AdminOrderListResp(
                        o.getOrderNo(),
                        o.getUserId() == null ? null : String.valueOf(o.getUserId()),
                        o.getTherapistId() == null ? null : String.valueOf(o.getTherapistId()),
                        o.getMerchantId() == null ? null : String.valueOf(o.getMerchantId()),
                        o.getStatus(),
                        OrderStatus.of(o.getStatus()).getLabel(),
                        String.valueOf(o.getPayAmount()),
                        o.getAppointTime(),
                        o.getCreatedAt()))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    public OrderDetailResp detail(String orderNo) {
        Order order = requireOrder(orderNo);
        OrderItem item = orderItemMapper.selectOne(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()).last("LIMIT 1"));
        return new OrderDetailResp(
                String.valueOf(order.getId()),
                order.getOrderNo(),
                order.getStatus(),
                OrderStatus.of(order.getStatus()).getLabel(),
                order.getConfirmStatus(),
                order.getServiceId() == null ? null : String.valueOf(order.getServiceId()),
                item == null ? null : item.getServiceName(),
                item == null ? null : item.getDuration(),
                String.valueOf(order.getAmount()),
                String.valueOf(order.getTravelFee()),
                String.valueOf(order.getDiscountAmount()),
                String.valueOf(order.getPayAmount()),
                order.getAppointTime(),
                order.getTherapistId() == null ? null : String.valueOf(order.getTherapistId()),
                order.getMerchantId() == null ? null : String.valueOf(order.getMerchantId()),
                maskAddressSnapshot(order.getAddressSnapshot()),
                order.getRemark(),
                order.getCancelReason(),
                order.getPayTime(),

                order.getConfirmStartTime(),
                order.getConfirmEndTime(),
order.getCreatedAt());
    }

    @Override
    public AdminFullTrackResp fullTrack(String orderNo) {
        Order order = requireOrder(orderNo);
        List<OrderTrack> tracks = orderTrackMapper.selectList(new LambdaQueryWrapper<OrderTrack>()
                .eq(OrderTrack::getOrderId, order.getId())
                .orderByAsc(OrderTrack::getCreatedAt));
        List<OrderStatusLog> logs = orderStatusLogMapper.selectList(new LambdaQueryWrapper<OrderStatusLog>()
                .eq(OrderStatusLog::getOrderId, order.getId())
                .orderByAsc(OrderStatusLog::getCreatedAt));
        List<TrackPointResp> points = tracks.stream()
                .map(t -> new TrackPointResp(t.getEventType(), eventTypeLabel(t.getEventType()),
                        t.getLongitude(), t.getLatitude(), t.getSnapshotImage(), t.getCreatedAt()))
                .toList();
        List<AdminFullTrackResp.StatusLogItem> logItems = logs.stream()
                .map(l -> new AdminFullTrackResp.StatusLogItem(
                        l.getFromStatus(), l.getToStatus(), l.getEvent(), l.getOperatorType(),
                        l.getOperatorId() == null ? null : String.valueOf(l.getOperatorId()),
                        l.getReason(), l.getCreatedAt()))
                .toList();
        return new AdminFullTrackResp(orderNo, order.getStatus(), points, logItems);
    }

    @Override
    public GpsTrailResp gpsTrail(String orderNo, LocalDateTime from, LocalDateTime to) {
        Order order = requireOrder(orderNo);
        LambdaQueryWrapper<OrderTrack> wrapper = new LambdaQueryWrapper<OrderTrack>()
                .eq(OrderTrack::getOrderId, order.getId())
                .isNotNull(OrderTrack::getLongitude)
                .isNotNull(OrderTrack::getLatitude);
        if (from != null) {
            wrapper.ge(OrderTrack::getCreatedAt, from);
        }
        if (to != null) {
            wrapper.le(OrderTrack::getCreatedAt, to);
        }
        wrapper.orderByAsc(OrderTrack::getCreatedAt);
        List<OrderTrack> tracks = orderTrackMapper.selectList(wrapper);

        List<GpsTrailPoint> points = new ArrayList<>();
        double totalMeters = 0;
        OrderTrack prev = null;
        for (OrderTrack t : tracks) {
            double distFromPrevM = 0;
            double speedKmh = 0;
            if (prev != null) {
                distFromPrevM = haversineMeters(prev.getLongitude().doubleValue(), prev.getLatitude().doubleValue(),
                        t.getLongitude().doubleValue(), t.getLatitude().doubleValue());
                totalMeters += distFromPrevM;
                long seconds = Duration.between(prev.getCreatedAt(), t.getCreatedAt()).toSeconds();
                if (seconds > 0 && distFromPrevM > 0) {
                    speedKmh = (distFromPrevM / 1000.0) / (seconds / 3600.0);
                }
            }
            points.add(new GpsTrailPoint(String.valueOf(t.getId()), t.getEventType(),
                    t.getLongitude(), t.getLatitude(),
                    BigDecimal.valueOf(speedKmh).setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.valueOf(distFromPrevM / 1000.0).setScale(3, RoundingMode.HALF_UP),
                    t.getCreatedAt()));
            prev = t;
        }
        return new GpsTrailResp(orderNo, points,
                BigDecimal.valueOf(totalMeters / 1000.0).setScale(3, RoundingMode.HALF_UP),
                points.size());
    }

    /** Haversine 大圆距离（米，地球半径 6371km）。 */
    private static double haversineMeters(double lng1, double lat1, double lng2, double lat2) {
        final double earthRadiusM = 6_371_000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * earthRadiusM * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }

    @Override
    public PageResult<AdminRefundResp> refundList(Integer status, int page, int pageSize) {
        LambdaQueryWrapper<OrderRefund> wrapper = new LambdaQueryWrapper<OrderRefund>()
                .eq(status != null, OrderRefund::getStatus, status)
                .orderByDesc(OrderRefund::getCreatedAt);
        Page<OrderRefund> result = orderRefundMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<AdminRefundResp> list = result.getRecords().stream()
                .map(r -> new AdminRefundResp(
                        String.valueOf(r.getId()), r.getOrderNo(), r.getRefundNo(),
                        String.valueOf(r.getRefundAmount()), r.getReason(), r.getRefundType(),
                        r.getStatus(), r.getAuditUser(), r.getCreatedAt()))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditRefund(Long refundId, RefundAuditReq req, long adminId) {
        OrderRefund refund = orderRefundMapper.selectById(refundId);
        if (refund == null) {
            throw new BusinessException(AdminOpsErrorCode.REFUND_NOT_FOUND);
        }
        if (refund.getStatus() == null || refund.getStatus() != 0) {
            throw new BusinessException(AdminOpsErrorCode.REFUND_ALREADY_HANDLED);
        }
        boolean approved = Boolean.TRUE.equals(req.approved());
        OrderEvent event = approved ? OrderEvent.APPROVE_REFUND : OrderEvent.REJECT_REFUND;
        // 25 §2.1：审核通过 9→10、驳回 9→7；fire 内部校验前置状态（非法转换 20007）并写 order_status_log
        orderStateMachine.fire(refund.getOrderNo(), event, OperatorType.ADMIN, adminId, req.remark());
        // 退款单状态 CAS 更新（WHERE status=0），并发重复审核归 40002
        OrderRefund update = new OrderRefund();
        update.setStatus(approved ? 1 : 4);
        update.setAuditUser(String.valueOf(adminId));
        int rows = orderRefundMapper.update(update, new LambdaUpdateWrapper<OrderRefund>()
                .eq(OrderRefund::getId, refundId)
                .eq(OrderRefund::getStatus, 0));
        if (rows != 1) {
            throw new BusinessException(AdminOpsErrorCode.AUDIT_CONFLICT);
        }
    }

    /** 查单（按订单编号），不存在抛 20033。 */
    private Order requireOrder(String orderNo) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    /** 轨迹事件中文（07 §2 order_track.event_type 列注释，非新增枚举）。 */
    private String eventTypeLabel(Integer eventType) {
        if (eventType == null) {
            return null;
        }
        return switch (eventType) {
            case 0 -> "已接单";
            case 1 -> "出发";
            case 2 -> "到达";
            case 3 -> "开始";
            case 4 -> "结束";
            case 5 -> "异常上报";
            case 9 -> "报警态";
            default -> "未知事件";
        };
    }

    /**
     * 地址快照脱敏：mask mobile 字段（19 §数据分级，运营端不可见完整手机号）。
     *
     * <p>JSON 解析异常返回原文（不阻断业务）。
     */
    private String maskAddressSnapshot(String json) {
        if (json == null || json.isBlank()) {
            return json;
        }
        try {
            ObjectNode node = (ObjectNode) objectMapper.readTree(json);
            if (node.has("mobile")) {
                String mobile = node.get("mobile").asText();
                if (mobile.length() >= 7) {
                    node.put("mobile", mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4));
                }
            }
            return node.toString();
        } catch (Exception e) {
            return json;
        }
    }

    // ==================== 派单调度（08 §5.5：pool / 强制取消 / stats） ====================

    @Override
    public List<AdminOrderPoolResp> pool() {
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.ASSIGN_PENDING.getValue())
                .orderByAsc(Order::getCreatedAt));
        return orders.stream().map(o -> {
            OrderItem item = orderItemMapper.selectOne(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, o.getId()).last("LIMIT 1"));
            return new AdminOrderPoolResp(
                    o.getOrderNo(),
                    item != null ? item.getServiceName() : null,
                    maskAddressSnapshot(o.getAddressSnapshot()),
                    o.getAppointTime(),
                    o.getCreatedAt(),
                    String.valueOf(o.getPayAmount()));
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String forceCancel(String orderNo, AdminOrderCancelReq req, long adminId) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        OrderStatus current = OrderStatus.of(order.getStatus());
        // 0/1/2→12（25 §2.1；状态机校验前置，非法状态 20007）
        orderStateMachine.fire(orderNo, OrderEvent.ADMIN_CANCEL, OperatorType.ADMIN, adminId,
                "运营强制取消：" + req.reason());
        // 回写取消信息（fire 已迁移 status）
        Order update = new Order();
        update.setId(order.getId());
        update.setCancelReason("运营强制取消：" + req.reason());
        update.setCancelUser(OperatorType.ADMIN.getValue());
        orderMapper.updateById(update);
        // 退款口径：未支付（0）无退款；已支付（1/2）全额退款（M1 Mock 通道，与 USER_CANCEL 同口径仅返回金额）
        return String.valueOf(current == OrderStatus.PAY_PENDING ? 0L : order.getPayAmount());
    }

    @Override
    public AdminDispatchStatsResp dispatchStats() {
        int pendingDispatchCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.ASSIGN_PENDING.getValue())).intValue();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        int todayNewOrderCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreatedAt, todayStart)).intValue();
        int todayDispatchedCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .ge(Order::getStatus, OrderStatus.ASSIGNED.getValue())
                .ge(Order::getCreatedAt, todayStart)).intValue();
        // 待派单平均等待时长（分钟，池内均值，空池为 0）
        List<Order> pendingOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .select(Order::getCreatedAt)
                .eq(Order::getStatus, OrderStatus.ASSIGN_PENDING.getValue()));
        long avgWaitMinutes = pendingOrders.isEmpty() ? 0L : (long) pendingOrders.stream()
                .mapToLong(o -> Duration.between(o.getCreatedAt(), LocalDateTime.now()).toMinutes())
                .average().orElse(0);
        return new AdminDispatchStatsResp(pendingDispatchCount, todayNewOrderCount,
                todayDispatchedCount, avgWaitMinutes);
    }
}
