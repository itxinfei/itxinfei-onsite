/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：履约服务实现（08 §3.4 / §2.5 G9 / §4.5）。
 */
package com.xinfei.xfdj.modules.order.service.impl;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.common.error.ParamException;
import com.xinfei.xfdj.modules.order.dto.ArriveReq;
import com.xinfei.xfdj.modules.order.dto.OrderTrackResp;
import com.xinfei.xfdj.modules.order.dto.TrackPointResp;
import com.xinfei.xfdj.modules.order.entity.Order;
import com.xinfei.xfdj.modules.order.entity.OrderItem;
import com.xinfei.xfdj.modules.order.entity.OrderTrack;
import com.xinfei.xfdj.modules.order.enums.OperatorType;
import com.xinfei.xfdj.modules.order.enums.OrderEvent;
import com.xinfei.xfdj.modules.order.error.DispatchErrorCode;
import com.xinfei.xfdj.modules.order.error.OrderErrorCode;
import com.xinfei.xfdj.modules.order.mapper.OrderItemMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderTrackMapper;
import com.xinfei.xfdj.modules.order.service.FulfillmentService;
import com.xinfei.xfdj.modules.order.statemachine.OrderStateMachine;
import com.xinfei.xfdj.modules.therapist.api.TherapistApi;
import com.xinfei.xfdj.modules.therapist.api.dto.TherapistDTO;
import com.xinfei.xfdj.starter.satoken.StpMerchantUtil;
import com.xinfei.xfdj.starter.satoken.TherapistContext;

import lombok.extern.slf4j.Slf4j;

/**
 * 履约服务实现（08 §3.4 / §2.5 G9 / §4.5）。
 *
 * <p>履约域事件经 {@link OrderStateMachine#fire} 驱动主状态迁移，
 * GPS 坐标与拍照凭证写 {@link OrderTrack}（event_type 语义见 07 §2）。
 *
 * <p>G9 验收双确认：confirm_status 为业务子态（0/1/2/3，25 §1.2），
 * 不占 status 值——CONFIRM_START 主状态 6→6 自环仅写日志，confirm_status 由本层回写。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Slf4j
@Service
public class FulfillmentServiceImpl implements FulfillmentService {

    /** 服务完成最短时长兜底（分钟，25 §4：max(15min, 标准时长×0.8)）。 */
    private static final int MIN_DURATION_FALLBACK_MINUTES = 15;

    /** 标准时长折扣系数（25 §4：实际时长 ≥ 标准×0.8）。 */
    private static final double DURATION_DISCOUNT = 0.8;

    /** 验收超时阈值（小时，25 §2.1：服务结束 24h 未确认默认通过）。 */
    private static final int CONFIRM_TIMEOUT_HOURS = 24;

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderTrackMapper trackMapper;
    private final OrderStateMachine stateMachine;
    private final TherapistApi therapistApi;
    private final TherapistContext therapistContext;

    public FulfillmentServiceImpl(OrderMapper orderMapper,
                                  OrderItemMapper orderItemMapper,
                                  OrderTrackMapper trackMapper,
                                  OrderStateMachine stateMachine,
                                  TherapistApi therapistApi,
                                  TherapistContext therapistContext) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.trackMapper = trackMapper;
        this.stateMachine = stateMachine;
        this.therapistApi = therapistApi;
        this.therapistContext = therapistContext;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void depart(Long therapistId, String orderNo) {
        Order order = requireTherapistOrder(therapistId, orderNo);
        Operator operator = resolveOperator(therapistId);
        stateMachine.fire(orderNo, OrderEvent.DEPART, operator.type(), operator.id(), "技师出发");
        writeTrack(order.getId(), 1, null, null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void arrive(Long therapistId, String orderNo, ArriveReq req) {
        Order order = requireTherapistOrder(therapistId, orderNo);
        Operator operator = resolveOperator(therapistId);
        stateMachine.fire(orderNo, OrderEvent.ARRIVE, operator.type(), operator.id(), "技师到达");
        // M1 仅记录坐标+凭证；GPS≤300m 距离校验 M2 接腾讯地图后补（01 §4.3）
        writeTrack(order.getId(), 2, req.longitude(), req.latitude(), req.image());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void start(Long therapistId, String orderNo, String image) {
        Order order = requireTherapistOrder(therapistId, orderNo);
        Operator operator = resolveOperator(therapistId);
        stateMachine.fire(orderNo, OrderEvent.START, operator.type(), operator.id(), "服务开始");
        writeTrack(order.getId(), 3, null, null, image);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long therapistId, String orderNo) {
        Order order = requireTherapistOrder(therapistId, orderNo);
        validateServiceDuration(order);
        Operator operator = resolveOperator(therapistId);
        stateMachine.fire(orderNo, OrderEvent.COMPLETE, operator.type(), operator.id(), "服务完成");
        // 回写服务结束时间
        Order update = new Order();
        update.setId(order.getId());
        update.setFulfillTime(LocalDateTime.now());
        orderMapper.updateById(update);
        writeTrack(order.getId(), 4, null, null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmStart(Long userId, String orderNo) {
        Order order = requireUserOrder(userId, orderNo);
        if (order.getConfirmStatus() != null && order.getConfirmStatus() != 0) {
            throw new ParamException("请勿重复发起验收确认");
        }
        // 主状态 6→6 自环（仅写日志），confirm_status 子态由本层承载
        stateMachine.fire(orderNo, OrderEvent.CONFIRM_START, OperatorType.USER, userId, "用户发起验收确认");
        Order update = new Order();
        update.setId(order.getId());
        update.setConfirmStatus(1);
        update.setConfirmStartTime(LocalDateTime.now());
        orderMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmEnd(Long userId, String orderNo) {
        Order order = requireUserOrder(userId, orderNo);
        if (order.getConfirmStatus() == null || order.getConfirmStatus() != 1) {
            throw new ParamException("请先发起验收确认");
        }
        stateMachine.fire(orderNo, OrderEvent.CONFIRM_END, OperatorType.USER, userId, "用户完成验收确认");
        Order update = new Order();
        update.setId(order.getId());
        update.setConfirmStatus(2);
        LocalDateTime now = LocalDateTime.now();
        update.setConfirmEndTime(now);
        update.setCompleteTime(now);
        orderMapper.updateById(update);
    }

    @Override
    public int autoConfirmTimeout() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(CONFIRM_TIMEOUT_HOURS);
        List<Order> pending = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 6)
                .lt(Order::getFulfillTime, threshold));
        int count = 0;
        for (Order order : pending) {
            try {
                stateMachine.fire(order.getOrderNo(), OrderEvent.CONFIRM_TIMEOUT,
                        OperatorType.SYSTEM, 0L, "验收超时" + CONFIRM_TIMEOUT_HOURS + "h默认通过");
                Order update = new Order();
                update.setId(order.getId());
                update.setConfirmStatus(3);
                update.setCompleteTime(LocalDateTime.now());
                orderMapper.updateById(update);
                count++;
            } catch (Exception e) {
                // CAS 冲突=用户已确认，属正常；其余异常单单兜底不阻断批量
                log.warn("验收超时兜底失败 orderNo={}: {}", order.getOrderNo(), e.getMessage());
            }
        }
        return count;
    }

    /** 内部轨迹查询（仅 trackForUser/trackForMerchant 归属校验后调用，无独立入口）。 */
    private List<TrackPointResp> track(String orderNo) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        List<OrderTrack> tracks = trackMapper.selectList(new LambdaQueryWrapper<OrderTrack>()
                .eq(OrderTrack::getOrderId, order.getId())
                .orderByAsc(OrderTrack::getCreatedAt));
        return tracks.stream().map(t -> new TrackPointResp(
                t.getEventType(),
                eventTypeLabel(t.getEventType()),
                t.getLongitude(),
                t.getLatitude(),
                t.getSnapshotImage(),
                t.getCreatedAt()
        )).toList();
    }

    @Override
    public OrderTrackResp trackForUser(Long userId, String orderNo) {
        // 1. 用户归属校验（越权防护）
        Order order = requireUserOrder(userId, orderNo);

        // 2. 轨迹点列表（复用 track，按时间升序）
        List<TrackPointResp> tracks = track(orderNo);

        // 3. 技师摘要（未派单为 null；PIPL：mobile 库内已脱敏存储，直接出参）
        OrderTrackResp.TherapistBrief therapist = null;
        if (order.getTherapistId() != null) {
            TherapistDTO t = therapistApi.getById(order.getTherapistId());
            if (t != null) {
                therapist = new OrderTrackResp.TherapistBrief(
                        String.valueOf(t.getId()), t.getName(), t.getAvatar(), t.getMobile());
            }
        }

        // 4. 当前位置：M1 取轨迹末点非空坐标（实时位置上报基建 M2 补）
        OrderTrackResp.Location currentLocation = null;
        for (int i = tracks.size() - 1; i >= 0; i--) {
            TrackPointResp point = tracks.get(i);
            if (point.longitude() != null && point.latitude() != null) {
                currentLocation = new OrderTrackResp.Location(
                        point.longitude(), point.latitude());
                break;
            }
        }

        return new OrderTrackResp(orderNo, order.getStatus(), therapist, tracks, currentLocation);
    }

    @Override
    public List<TrackPointResp> trackForMerchant(Long merchantId, String orderNo) {
        // 商户归属校验（越权防护：仅本商户订单可查轨迹，含 GPS 坐标与拍照凭证）
        requireMerchantOrder(merchantId, orderNo);
        return track(orderNo);
    }

    // ==================== 内部方法 ====================

    /**
     * 解析实际操作主体（08 §3 M1 双主体）：商户代操作记 {@link OperatorType#MERCHANT_DELEGATE}
     * ＋商户 ID；技师本人记 {@link OperatorType#THERAPIST}＋技师 ID（order_status_log.operator_type）。
     */
    private Operator resolveOperator(Long therapistId) {
        if (therapistContext.isMerchantDelegate()) {
            return new Operator(OperatorType.MERCHANT_DELEGATE, StpMerchantUtil.getMerchantId());
        }
        return new Operator(OperatorType.THERAPIST, therapistId);
    }

    /** 状态机操作主体（类型 + ID）。 */
    private record Operator(OperatorType type, Long id) {
    }

    /** 查单并校验技师归属（越权防护）。 */
    private Order requireTherapistOrder(Long therapistId, String orderNo) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        if (order.getTherapistId() == null || !order.getTherapistId().equals(therapistId)) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    /** 查单并校验用户归属（越权防护，同 TicketServiceImpl.requireOwnedTicket 范式）。 */
    private Order requireUserOrder(Long userId, String orderNo) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    /** 查单并校验商户归属（越权防护：不存在与无权同报，防探测）。 */
    private Order requireMerchantOrder(Long merchantId, String orderNo) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        if (order.getMerchantId() == null || !order.getMerchantId().equals(merchantId)) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    /**
     * 服务完成时长校验（25 §4）：实际服务时长 ≥ max(15min, 标准时长×0.8)。
     *
     * <p>服务开始时间取 order_track event=3 的 createdAt；
     * 标准时长取 OrderItem.duration（分钟）。
     */
    private void validateServiceDuration(Order order) {
        OrderTrack startTrack = trackMapper.selectOne(new LambdaQueryWrapper<OrderTrack>()
                .eq(OrderTrack::getOrderId, order.getId())
                .eq(OrderTrack::getEventType, 3)
                .orderByDesc(OrderTrack::getCreatedAt)
                .last("LIMIT 1"));
        if (startTrack == null) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID, "服务开始记录缺失，无法校验服务时长");
        }
        OrderItem item = orderItemMapper.selectOne(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()).last("LIMIT 1"));
        int standardMinutes = item != null && item.getDuration() != null ? item.getDuration() : 0;
        long threshold = Math.max(MIN_DURATION_FALLBACK_MINUTES, (long) (standardMinutes * DURATION_DISCOUNT));
        long actualMinutes = Duration.between(startTrack.getCreatedAt(), LocalDateTime.now()).toMinutes();
        if (actualMinutes < threshold) {
            throw new BusinessException(DispatchErrorCode.SERVICE_DURATION_INSUFFICIENT,
                    "实际服务时长 " + actualMinutes + "min，不足最低要求 " + threshold + "min");
        }
    }

    /** 写履约轨迹记录（fire 后调用，orderId 来自已查订单实体）。 */
    private void writeTrack(Long orderId, int eventType, BigDecimal longitude,
                            BigDecimal latitude, String image) {
        OrderTrack track = new OrderTrack();
        track.setOrderId(orderId);
        track.setEventType(eventType);
        track.setLongitude(longitude);
        track.setLatitude(latitude);
        track.setSnapshotImage(image);
        trackMapper.insert(track);
    }

    /** 事件类型中文（07 §2 order_track.event_type）。 */
    private String eventTypeLabel(int eventType) {
        return switch (eventType) {
            case 0 -> "已接单";
            case 1 -> "出发";
            case 2 -> "到达";
            case 3 -> "开始";
            case 4 -> "结束";
            case 5 -> "异常上报";
            case 9 -> "报警";
            default -> "未知";
        };
    }
}