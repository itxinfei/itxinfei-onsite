/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：履约服务实现（08 §3.4 / §2.5 G9 / §4.5）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.order.dto.ArriveReq;
import com.itxinfei.onsite.modules.order.dto.ExtendReq;
import com.itxinfei.onsite.modules.order.dto.ExtendResp;
import com.itxinfei.onsite.modules.order.dto.OrderTrackResp;
import com.itxinfei.onsite.modules.order.dto.TrackPointResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderItem;
import com.itxinfei.onsite.modules.order.entity.OrderTrack;
import com.itxinfei.onsite.modules.order.entity.PayRecord;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.DispatchErrorCode;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderItemMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderTrackMapper;
import com.itxinfei.onsite.modules.order.mapper.PayRecordMapper;
import com.itxinfei.onsite.modules.order.service.FulfillmentService;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;
import com.itxinfei.onsite.starter.satoken.TherapistContext;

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
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
public class FulfillmentServiceImpl implements FulfillmentService {

    /** 服务完成最短时长兜底（分钟，25 §4：max(15min, 标准时长×0.8)）。 */
    private static final int MIN_DURATION_FALLBACK_MINUTES = 15;

    /** 标准时长折扣系数（25 §4：实际时长 ≥ 标准×0.8）。 */
    private static final double DURATION_DISCOUNT = 0.8;

    /** G9 自动完成配置键（35 §3 #3，单位秒；0 表示不自动完成）。 */
    private static final String AUTO_COMPLETE_SECONDS_KEY = "order.seconds_to_auto_complete";

    /** G9 自动完成默认超时（秒，86400 = 24h）。 */
    private static final int DEFAULT_AUTO_COMPLETE_SECONDS = 86_400;

    /** 加钟补差价单 pay_no 前缀（与主支付单区分，便于按前缀检索待支付加钟）。 */
    private static final String EXTEND_PAY_NO_PREFIX = "EX";

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderTrackMapper trackMapper;
    private final PayRecordMapper payRecordMapper;
    private final OrderStateMachine stateMachine;
    private final TherapistApi therapistApi;
    private final TherapistContext therapistContext;
    private final ConfigService configService;
    private final TransactionTemplate transactionTemplate;

    public FulfillmentServiceImpl(OrderMapper orderMapper,
                                  OrderItemMapper orderItemMapper,
                                  OrderTrackMapper trackMapper,
                                  PayRecordMapper payRecordMapper,
                                  OrderStateMachine stateMachine,
                                  TherapistApi therapistApi,
                                  TherapistContext therapistContext,
                                  ConfigService configService,
                                  PlatformTransactionManager transactionManager) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.trackMapper = trackMapper;
        this.payRecordMapper = payRecordMapper;
        this.stateMachine = stateMachine;
        this.therapistApi = therapistApi;
        this.therapistContext = therapistContext;
        this.configService = configService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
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
        applyConfirmEnd(order, OperatorType.USER, userId, "用户完成验收确认");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmComplete(Long userId, String orderNo) {
        requireUserOrder(userId, orderNo);
        // 主状态 6→6 确认自环（仅写 order_status_log 留痕，08 §2.5：不迁移状态、不动 confirm_status）
        stateMachine.fire(orderNo, OrderEvent.CONFIRM_COMPLETE, OperatorType.USER, userId, "用户确认服务完成（仅留痕）");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmEndAsTherapist(Long therapistId, String orderNo) {
        Order order = requireTherapistOrder(therapistId, orderNo);
        applyConfirmEnd(order, OperatorType.THERAPIST, therapistId, "技师端代用户完成验收确认");
    }

    /**
     * G9 验收完成公共路径（C 端 confirm-end 与技师端 user-confirm-end 共用）。
     *
     * <p>幂等兜底（08 §2.5）：confirm_status=0/1 语义等价——0 时自动补发
     * confirm-start(0→1) 后立即 confirm-end(1→2)；已完成（2/3）直接幂等返回。
     */
    private void applyConfirmEnd(Order order, OperatorType operatorType, Long operatorId, String reason) {
        Integer confirmStatus = order.getConfirmStatus() == null ? 0 : order.getConfirmStatus();
        if (confirmStatus == 2 || confirmStatus == 3) {
            // 已验收/超时默认通过：幂等返回，不重复推进状态
            return;
        }
        if (confirmStatus == 0) {
            // 补发 confirm-start（6→6 自环，confirm_status 0→1）
            stateMachine.fire(order.getOrderNo(), OrderEvent.CONFIRM_START,
                    operatorType, operatorId, "自动补发验收确认发起");
            Order startUpdate = new Order();
            startUpdate.setId(order.getId());
            startUpdate.setConfirmStatus(1);
            startUpdate.setConfirmStartTime(LocalDateTime.now());
            orderMapper.updateById(startUpdate);
        }
        stateMachine.fire(order.getOrderNo(), OrderEvent.CONFIRM_END, operatorType, operatorId, reason);
        Order update = new Order();
        update.setId(order.getId());
        update.setConfirmStatus(2);
        LocalDateTime now = LocalDateTime.now();
        update.setConfirmEndTime(now);
        update.setCompleteTime(now);
        orderMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExtendResp extend(Long therapistId, String orderNo, ExtendReq req) {
        // 05 §7 第 7 批⑯：加钟仅技师本人发起，商户代操作不在授权范围
        if (therapistContext.isMerchantDelegate()) {
            throw new ParamException("商户代操作不支持发起加钟，请由技师本人在技师端操作");
        }
        if (req.addMinutes() % 15 != 0) {
            throw new ParamException("加钟时长须为 15 分钟的整数倍");
        }
        Order order = requireTherapistOrder(therapistId, orderNo);
        if (order.getStatus() == null || order.getStatus() != OrderStatus.IN_SERVICE.getValue()) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID,
                    "仅服务中订单可发起加钟");
        }

        // 折算差价：原服务项目单价 × 追加时长（38 §3.4，无独立加钟配置键）
        OrderItem base = firstOrderItem(order.getId());
        if (base == null || base.getDuration() == null || base.getDuration() <= 0 || base.getPrice() == null) {
            throw new ParamException("缺少服务时长/价格快照，无法折算加钟差价");
        }
        long amount = Math.max(1L,
                Math.round(base.getPrice() * 1.0 * req.addMinutes() / base.getDuration()));

        // 同一订单同时只允许一张待支付补差价单，避免重复加钟叠加
        Long pending = payRecordMapper.selectCount(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getOrderNo, orderNo)
                .eq(PayRecord::getPayStatus, 0)
                .likeRight(PayRecord::getPayNo, EXTEND_PAY_NO_PREFIX));
        if (pending != null && pending > 0) {
            throw new ParamException("已有待用户确认的加钟补差价单，请等待用户支付");
        }

        Operator operator = resolveOperator(therapistId);
        stateMachine.fire(orderNo, OrderEvent.EXTEND, operator.type(), operator.id(),
                "技师发起加钟 " + req.addMinutes() + " 分钟，补差价 " + amount + " 分");

        PayRecord record = new PayRecord();
        record.setPayNo(EXTEND_PAY_NO_PREFIX + UUID.randomUUID().toString().replace("-", ""));
        record.setOrderNo(orderNo);
        record.setPayAmount(amount);
        record.setPayType(1);
        record.setPayStatus(0);
        record.setThirdCallback("{\"extendMinutes\":" + req.addMinutes() + "}");
        payRecordMapper.insert(record);

        return new ExtendResp(orderNo, req.addMinutes(), String.valueOf(amount));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void extendConfirm(Long userId, String orderNo) {
        Order order = requireUserOrder(userId, orderNo);
        PayRecord pending = payRecordMapper.selectOne(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getOrderNo, orderNo)
                .eq(PayRecord::getPayStatus, 0)
                .likeRight(PayRecord::getPayNo, EXTEND_PAY_NO_PREFIX)
                .orderByDesc(PayRecord::getCreatedAt)
                .last("LIMIT 1"));
        if (pending == null) {
            throw new ParamException("没有待支付的加钟补差价单");
        }

        stateMachine.fire(orderNo, OrderEvent.EXTEND_CONFIRM, OperatorType.USER, userId,
                "用户确认加钟补差价 " + pending.getPayAmount() + " 分");

        // 落加钟明细（45 T4 承载表 = order_item）
        int addMinutes = parseExtendMinutes(pending.getThirdCallback());
        OrderItem base = firstOrderItem(order.getId());
        OrderItem extendItem = new OrderItem();
        extendItem.setOrderId(order.getId());
        extendItem.setServiceId(base != null ? base.getServiceId() : order.getServiceId());
        extendItem.setServiceName("加钟 +" + addMinutes + "min");
        extendItem.setDuration(addMinutes);
        extendItem.setPrice(pending.getPayAmount());
        extendItem.setQuantity(1);
        orderItemMapper.insert(extendItem);

        // M1 Mock 通道：补差价单直接置为已支付
        PayRecord paid = new PayRecord();
        paid.setId(pending.getId());
        paid.setPayStatus(2);
        paid.setPaidAt(LocalDateTime.now());
        paid.setThirdPayNo("MOCK-" + pending.getPayNo());
        payRecordMapper.updateById(paid);

        // 补差价计入订单实付（29 §4.1 佣金基数 = 服务费 + 加项 + 加钟）
        long basePayAmount = order.getPayAmount() == null ? 0L : order.getPayAmount();
        Order orderUpdate = new Order();
        orderUpdate.setId(order.getId());
        orderUpdate.setPayAmount(basePayAmount + pending.getPayAmount());
        orderMapper.updateById(orderUpdate);
    }

    @Override
    public int autoConfirmTimeout() {
        int timeoutSeconds = configService.getInt(AUTO_COMPLETE_SECONDS_KEY, DEFAULT_AUTO_COMPLETE_SECONDS);
        if (timeoutSeconds == 0) {
            return 0;
        }
        LocalDateTime threshold = LocalDateTime.now().minusSeconds(timeoutSeconds);
        List<Order> pending = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 6)
                .in(Order::getConfirmStatus, 0, 1)
                .lt(Order::getFulfillTime, threshold));
        int count = 0;
        for (Order order : pending) {
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    stateMachine.fire(order.getOrderNo(), OrderEvent.CONFIRM_TIMEOUT,
                            OperatorType.SYSTEM, 0L, "验收超时" + timeoutSeconds + "s默认通过");
                    Order update = new Order();
                    update.setId(order.getId());
                    update.setConfirmStatus(3);
                    update.setCompleteTime(LocalDateTime.now());
                    if (orderMapper.updateById(update) != 1) {
                        throw new IllegalStateException("验收超时子态回写失败");
                    }
                });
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

    /** 取订单首个服务项（加钟折算基准；order_item 无排序字段，按 ID 升序取原始项）。 */
    private OrderItem firstOrderItem(Long orderId) {
        return orderItemMapper.selectOne(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId)
                .orderByAsc(OrderItem::getId)
                .last("LIMIT 1"));
    }

    /** 从补差价单 third_callback 解析加钟分钟数（M1 写值格式 {"extendMinutes":N}）。 */
    private int parseExtendMinutes(String thirdCallback) {
        if (thirdCallback == null) {
            throw new ParamException("加钟补差价单缺少时长信息");
        }
        try {
            String value = thirdCallback.replaceAll("[^0-9]", "");
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ParamException("加钟补差价单时长信息非法");
        }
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