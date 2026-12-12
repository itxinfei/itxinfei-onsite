/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：派单服务实现（08 §4.4 / §3.4 / §5.5）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.order.dto.AssignReq;
import com.itxinfei.onsite.modules.order.dto.DispatchOrderResp;
import com.itxinfei.onsite.modules.order.dto.OrderDetailResp;
import com.itxinfei.onsite.modules.order.dto.RejectReq;
import com.itxinfei.onsite.modules.order.dto.UrgeResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderItem;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.DispatchErrorCode;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderItemMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.service.DispatchService;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;
import com.itxinfei.onsite.modules.therapist.api.NearbyTherapistDTO;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;
import com.itxinfei.onsite.starter.satoken.TherapistContext;

import lombok.extern.slf4j.Slf4j;

/**
 * 派单服务实现（08 §4.4 / §3.4 / §5.5）。
 *
 * <p>状态机派单域事件直接复用 {@link OrderStateMachine#fire}（转换边已全量注册）；
 * 技师校验经 {@link TherapistApi} 契约（跨模块不直注 TherapistMapper）。
 *
 * <p>M1 简化决策：
 * <ul>
 *   <li>超时兜底：@Scheduled 替代 XXL-Job（基建未引入，M2 切换）；赠券 M3 补（M1 仅日志）</li>
 *   <li>全款退：M1 仅回写 cancel 信息，真实退款链路 M2（同 OrderServiceImpl.cancel 范式）</li>
 *   <li>服务半径校验（30013）：M1 无 GPS 坐标池数据，跳过；M2 接腾讯地图后补</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
public class DispatchServiceImpl implements DispatchService {

    /** 派单超时参数 key（35 #4，默认 10 min，值域 1-30）。 */
    private static final String KEY_DISPATCH_TIMEOUT = "order.dispatch_timeout_minutes";

    /** 超时赠券参数 key（35 #2，默认 2，≥1；0=不发）。 */
    private static final String KEY_AUTO_CANCEL_COUPON = "order.auto_cancel_coupon_id";

    /** 催单频控窗口（秒，08 §4.4：1 次/5min，同 C 端口径）。 */
    private static final int URGE_INTERVAL_SECONDS = 300;

    /** 催单计数 key TTL（小时，避免无限增长）。 */
    private static final int URGE_COUNT_TTL_HOURS = 24;

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderStateMachine stateMachine;
    private final TherapistApi therapistApi;
    private final ConfigService configService;
    private final ObjectMapper objectMapper;
    private final RedissonClient redissonClient;
    private final TherapistContext therapistContext;

    public DispatchServiceImpl(OrderMapper orderMapper,
                               OrderItemMapper orderItemMapper,
                               OrderStateMachine stateMachine,
                               TherapistApi therapistApi,
                               ConfigService configService,
                               ObjectMapper objectMapper,
                               RedissonClient redissonClient,
                               TherapistContext therapistContext) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.stateMachine = stateMachine;
        this.therapistApi = therapistApi;
        this.configService = configService;
        this.objectMapper = objectMapper;
        this.redissonClient = redissonClient;
        this.therapistContext = therapistContext;
    }

    // ==================== 商户端 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assign(Long merchantId, String orderNo, AssignReq req) {
        Order order = requireMerchantOrder(merchantId, orderNo);
        validateTherapistForAssign(req.therapistId(), merchantId);
        Order updated = stateMachine.fire(orderNo, OrderEvent.ASSIGN, OperatorType.MERCHANT, merchantId, req.remark());
        updateTherapistId(updated.getId(), req.therapistId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reassign(Long merchantId, String orderNo, AssignReq req) {
        Order order = requireMerchantOrder(merchantId, orderNo);
        validateTherapistForAssign(req.therapistId(), merchantId);
        // REASSIGN 状态机自动判断 1→1 回池 / 2→2 改派
        stateMachine.fire(orderNo, OrderEvent.REASSIGN, OperatorType.MERCHANT, merchantId, req.remark());
        updateTherapistId(order.getId(), req.therapistId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectByMerchant(Long merchantId, String orderNo, RejectReq req) {
        requireMerchantOrder(merchantId, orderNo);
        Order updated = stateMachine.fire(orderNo, OrderEvent.MERCHANT_REJECT, OperatorType.MERCHANT, merchantId, req.reason());
        // 回写取消信息（全款退 M2 真实退款链路，M1 仅留痕）
        Order update = new Order();
        update.setId(updated.getId());
        update.setCancelReason(req.reason() != null ? req.reason() : "商户拒单");
        update.setCancelUser(OperatorType.MERCHANT.getValue());
        orderMapper.updateById(update);
    }

    @Override
    public UrgeResp urgeByMerchant(Long merchantId, String orderNo) {
        Order order = requireMerchantOrder(merchantId, orderNo);

        // 1. 状态域校验：仅 status ∈ [2 已派单, 3 技师出发] 可催（08 §4.4，商户催技师）
        int status = order.getStatus();
        if (status != OrderStatus.ASSIGNED.getValue()
                && status != OrderStatus.DEPARTED.getValue()) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID,
                    "订单当前状态不支持催单");
        }

        // 2. Redis SETNX 频控：key 区分主体 m:（08 §4.4，同 C 端口径，TTL 300s）
        RBucket<String> urgeLock = redissonClient.getBucket("itxinfei-onsite:order:urge:m:" + orderNo);
        if (!urgeLock.trySet("1", URGE_INTERVAL_SECONDS, TimeUnit.SECONDS)) {
            throw new BusinessException(SystemErrorCode.RATE_LIMIT);
        }

        // 3. 累计催单次数
        RAtomicLong counter = redissonClient.getAtomicLong("itxinfei-onsite:order:urge:count:m:" + orderNo);
        long urgeCount = counter.incrementAndGet();
        if (urgeCount == 1) {
            counter.expire(Duration.ofHours(URGE_COUNT_TTL_HOURS));
        }

        // 4. 通知对象=技师（M1 订阅消息 Mock；M2 IM 通道并行）；零库表写入同 C 端口径
        return new UrgeResp((int) urgeCount, URGE_INTERVAL_SECONDS);
    }

    // ==================== 技师端 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptByTherapist(Long therapistId, String orderNo) {
        requireTherapistOrder(therapistId, orderNo);
        // 2→2 自环，仅写日志留痕
        Operator operator = resolveOperator(therapistId);
        stateMachine.fire(orderNo, OrderEvent.THERAPIST_ACCEPT, operator.type(), operator.id(), "技师接单确认");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grab(Long therapistId, String orderNo) {
        validateTherapistForAssign(therapistId, null);
        // CAS 竞争：多技师并发抢单，状态机 WHERE status=1 保证唯一胜出
        Operator operator = resolveOperator(therapistId);
        Order updated = stateMachine.fire(orderNo, OrderEvent.GRAB, operator.type(), operator.id(), "抢单");
        updateTherapistId(updated.getId(), therapistId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectByTherapist(Long therapistId, String orderNo, RejectReq req) {
        requireTherapistOrder(therapistId, orderNo);
        Operator operator = resolveOperator(therapistId);
        stateMachine.fire(orderNo, OrderEvent.THERAPIST_REJECT, operator.type(), operator.id(), req.reason());
        // 2→1 回池：清空 therapistId
        updateTherapistId(orderMapper.findByNo(orderNo).getId(), null);
    }

    @Override
    public List<DispatchOrderResp> listDispatchedByTherapist(Long therapistId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getTherapistId, therapistId)
                .eq(Order::getStatus, OrderStatus.ASSIGNED.getValue())
                .orderByDesc(Order::getCreatedAt);
        return toDispatchList(orderMapper.selectList(wrapper));
    }

    @Override
    public List<DispatchOrderResp> listGrabPool() {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.ASSIGN_PENDING.getValue())
                .orderByDesc(Order::getCreatedAt);
        return toDispatchList(orderMapper.selectList(wrapper));
    }

    @Override
    public List<NearbyTherapistDTO> searchNearbyTherapists(BigDecimal longitude, BigDecimal latitude, double radiusKm) {
        return therapistApi.searchNearby(longitude, latitude, radiusKm);
    }

    // ==================== 运营端 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forceAssign(Long adminId, String orderNo, AssignReq req) {
        validateTherapistForAssign(req.therapistId(), null);
        Order updated = stateMachine.fire(orderNo, OrderEvent.FORCE_ASSIGN, OperatorType.ADMIN, adminId, req.remark());
        updateTherapistId(updated.getId(), req.therapistId());
    }

    // ==================== 超时兜底 ====================

    @Override
    public int autoCancelTimeout() {
        int timeoutMinutes = configService.getInt(KEY_DISPATCH_TIMEOUT, 10);
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(timeoutMinutes);

        // status=1 待接单 且 支付时间早于阈值
        List<Order> timeoutOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.ASSIGN_PENDING.getValue())
                .lt(Order::getPayTime, threshold));

        int count = 0;
        for (Order order : timeoutOrders) {
            try {
                stateMachine.fire(order.getOrderNo(), OrderEvent.AUTO_CANCEL_TIMEOUT,
                        OperatorType.SYSTEM, null, "派单超时自动取消");
                Order update = new Order();
                update.setId(order.getId());
                update.setCancelReason("派单超时自动取消（" + timeoutMinutes + "min）");
                update.setCancelUser(OperatorType.SYSTEM.getValue());
                orderMapper.updateById(update);
                count++;
                log.info("派单超时自动取消: orderNo={}, payTime={}", order.getOrderNo(), order.getPayTime());
            } catch (Exception e) {
                // 单单失败不阻断批量（CAS 冲突=已被派走，属正常）
                log.warn("派单超时取消失败（可能已被派走）: orderNo={}, err={}", order.getOrderNo(), e.getMessage());
            }
        }
        if (count > 0) {
            int couponId = configService.getInt(KEY_AUTO_CANCEL_COUPON, 2);
            log.info("派单超时兜底本轮取消 {} 单，赠券参数 couponId={}（M1 仅日志，赠券 M3 补）", count, couponId);
        }
        return count;
    }

    // ==================== 商户订单管理 ====================

    @Override
    public List<DispatchOrderResp> listByMerchant(Long merchantId, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .orderByDesc(Order::getCreatedAt);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        return toDispatchList(orderMapper.selectList(wrapper));
    }

    @Override
    public PageResult<DispatchOrderResp> listByTherapist(Long therapistId, Integer status, int page, int pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getTherapistId, therapistId)
                .orderByDesc(Order::getCreatedAt);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        Page<Order> result = orderMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(result.getTotal(), page, pageSize, toDispatchList(result.getRecords()));
    }

    @Override
    public List<DispatchOrderResp> listPendingByMerchant(Long merchantId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .eq(Order::getStatus, OrderStatus.ASSIGN_PENDING.getValue())
                .orderByDesc(Order::getCreatedAt);
        return toDispatchList(orderMapper.selectList(wrapper));
    }

    @Override
    public OrderDetailResp merchantDetail(Long merchantId, String orderNo) {
        Order order = requireMerchantOrder(merchantId, orderNo);
        OrderItem item = orderItemMapper.selectOne(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()).last("LIMIT 1"));
        OrderStatus status = OrderStatus.of(order.getStatus());
        return new OrderDetailResp(
                String.valueOf(order.getId()),
                order.getOrderNo(),
                order.getStatus(),
                status.getLabel(),
                order.getConfirmStatus(),
                order.getServiceId() == null ? null : String.valueOf(order.getServiceId()),
                item != null ? item.getServiceName() : null,
                item != null ? item.getDuration() : null,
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

    /** 查单并校验商户归属（越权防护：商户 A 不操作商户 B 订单）。 */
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

    /** 查单并校验技师归属（越权防护：技师 A 不操作技师 B 订单）。 */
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

    /**
     * 派单前技师校验（25 §4 L103）：
     * 存在(30005) → 归属商户(30006，仅商户指派校验) → 上岗(30007) → 在线(30014) → 非服务中(30012)。
     * 服务半径(30013) M1 无 GPS 数据跳过。
     *
     * @param therapistId 技师 ID
     * @param merchantId  商户 ID（商户指派/改派时校验本店归属；抢单/运营强制传 null 跳过）
     */
    private void validateTherapistForAssign(Long therapistId, Long merchantId) {
        TherapistDTO therapist = therapistApi.getById(therapistId);
        if (therapist == null) {
            throw new BusinessException(DispatchErrorCode.THERAPIST_NOT_FOUND);
        }
        if (merchantId != null && (therapist.getMerchantId() == null || !therapist.getMerchantId().equals(merchantId))) {
            throw new BusinessException(DispatchErrorCode.MERCHANT_NO_PERMISSION);
        }
        if (therapist.getStatus() == null || therapist.getStatus() != 1) {
            throw new BusinessException(DispatchErrorCode.THERAPIST_NOT_APPROVED);
        }
        if (therapist.getOnlineStatus() == null || therapist.getOnlineStatus() == 0) {
            throw new BusinessException(DispatchErrorCode.THERAPIST_OFFLINE);
        }
        if (therapist.getOnlineStatus() == 2) {
            throw new BusinessException(DispatchErrorCode.THERAPIST_IN_SERVICE);
        }
    }

    /** 回写 order.therapist_id（new Order + updateById，MP 非 null 更新不覆盖 status）。 */
    private void updateTherapistId(Long orderId, Long therapistId) {
        Order update = new Order();
        update.setId(orderId);
        update.setTherapistId(therapistId);
        orderMapper.updateById(update);
    }

    /** 订单列表 → 派单视角列表项。 */
    private List<DispatchOrderResp> toDispatchList(List<Order> orders) {
        return orders.stream().map(o -> new DispatchOrderResp(
                o.getOrderNo(),
                o.getStatus(),
                OrderStatus.of(o.getStatus()).getLabel(),
                null, // serviceName 跨模块查询留 Week6+
                extractAddress(o.getAddressSnapshot()),
                o.getAppointTime(),
                o.getPayAmount(),
                o.getTherapistId(),
                o.getCreatedAt()
        )).toList();
    }

    /** 从 address_snapshot JSON 提取地址摘要。 */
    private String extractAddress(String addressSnapshot) {
        if (addressSnapshot == null || addressSnapshot.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(addressSnapshot);
            return node.has("address") ? node.get("address").asText() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 地址快照脱敏：mask mobile 字段（19 §数据分级，商户端不可见完整手机号；M2 接虚拟号隐私通话）。
     *
     * <p>仅脱敏 mobile；address/经纬度为派单必需信息保留原文。JSON 解析异常返回原文（不阻断业务）。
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
}