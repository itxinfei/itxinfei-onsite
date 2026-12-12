/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单核心服务实现（08 §2.5）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;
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
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderItem;
import com.itxinfei.onsite.modules.order.entity.OrderRefund;
import com.itxinfei.onsite.modules.order.entity.Review;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderItemMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderRefundMapper;
import com.itxinfei.onsite.modules.order.mapper.ReviewMapper;
import com.itxinfei.onsite.modules.order.service.OrderService;
import com.itxinfei.onsite.modules.order.service.RefundRuleService;
import com.itxinfei.onsite.modules.order.service.RefundRuleService.RefundQuote;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;
import com.itxinfei.onsite.modules.user.api.dto.UserAddressDTO;

/**
 * 订单核心服务实现（08 §2.5）。
 *
 * <p>M1 简化决策（实施方案确认）：
 * <ul>
 *   <li>优惠券：couponId 接收但 discountAmount=0，M3 营销模块生效后补全（07 coupon 表注"M3 生效"）</li>
 *   <li>出行费 type=1 按距离：M1 固定 1500 分兜底，M2 接腾讯地图（15 §8）</li>
 *   <li>取消退款：M1 仅试算 refundAmount 返回，实际退款 M2 接微信退款通道</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class OrderServiceImpl implements OrderService {

    /** 服务归属模式（07 service.merchant_mode）：1 平台自营 / 2 商户自营。 */
    private static final int MERCHANT_MODE_PLATFORM = 1;

    /** 出行费 type=1 按距离的 M1 兜底值（分，M2 接腾讯地图后废除）。 */
    private static final long TRAVEL_FEE_FALLBACK = 1500L;

    /** 支付超时分钟数（25 §1.1 状态 0：超时 15min 自动取消）。 */
    private static final int PAY_TIMEOUT_MINUTES = 15;

    /** 催单频控窗口（秒，08 §2.7：1 次/5min，SETNX TTL 300s）。 */
    private static final int URGE_INTERVAL_SECONDS = 300;

    /** 催单计数 key TTL（小时，避免无限增长；跨频控窗口累计）。 */
    private static final int URGE_COUNT_TTL_HOURS = 24;

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderRefundMapper orderRefundMapper;
    private final OrderStateMachine stateMachine;
    private final CatalogApi catalogApi;
    private final UserApi userApi;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;
    private final RefundRuleService refundRuleService;
    private final ReviewMapper reviewMapper;

    public OrderServiceImpl(OrderMapper orderMapper,
                            OrderItemMapper orderItemMapper,
                            OrderRefundMapper orderRefundMapper,
                            OrderStateMachine stateMachine,
                            CatalogApi catalogApi,
                            UserApi userApi,
                            RedissonClient redissonClient,
                            ObjectMapper objectMapper,
                            RefundRuleService refundRuleService,
                            ReviewMapper reviewMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.orderRefundMapper = orderRefundMapper;
        this.stateMachine = stateMachine;
        this.catalogApi = catalogApi;
        this.userApi = userApi;
        this.redissonClient = redissonClient;
        this.objectMapper = objectMapper;
        this.refundRuleService = refundRuleService;
        this.reviewMapper = reviewMapper;
    }

    @Override
    public OrderCalcResp calc(Long userId, OrderCalcReq req) {
        ServiceItemDTO service = catalogApi.getOnSaleById(req.serviceId());
        long amount = service.getPrice();
        long travelFee = calcTravelFee(service);
        // M1 优惠券不抵扣（M3 营销模块生效）
        long discountAmount = 0L;
        long payAmount = amount + travelFee - discountAmount;
        return new OrderCalcResp(
                String.valueOf(amount),
                String.valueOf(travelFee),
                String.valueOf(discountAmount),
                String.valueOf(payAmount));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderCreateResp create(Long userId, OrderCreateReq req) {
        // 1. 校验项目上架 + 取价格
        ServiceItemDTO service = catalogApi.getOnSaleById(req.serviceId());

        // 2. 校验预约时间为未来
        if (!req.appointTime().isAfter(LocalDateTime.now())) {
            throw new ParamException("预约时间必须晚于当前时间");
        }

        // 3. 酒店场景必填校验（08 行 246）
        if (req.sceneType() != null && req.sceneType() == 2) {
            if (req.hotelName() == null || req.hotelName().isBlank()
                    || req.roomNo() == null || req.roomNo().isBlank()) {
                throw new ParamException("酒店场景需填写酒店名和房间号");
            }
        }

        // 4. 取用户 + 地址
        UserDTO user = userApi.getById(userId);
        if (user == null) {
            throw new ParamException("用户不存在");
        }
        UserAddressDTO address = userApi.getAddressById(req.addressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new ParamException("地址不存在或不属于当前用户");
        }

        // 5. 算金额
        long amount = service.getPrice();
        long travelFee = calcTravelFee(service);
        long discountAmount = 0L;
        long payAmount = amount + travelFee - discountAmount;

        // 6. 构建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setUserName(user.getNickname());
        order.setUserMobile(user.getMobile());
        order.setAddressId(req.addressId());
        order.setAddressSnapshot(buildAddressSnapshot(address));
        order.setTherapistId(req.therapistId());
        // O-111 乙案：归属模式显式判定——平台自营(mode=1)归 0（平台运营承接、商户端不可见）；
        // 商户自营(mode=2)归 merchant_id；mode 缺省按「有 merchant_id 即商户自营」兼容存量数据
        Integer merchantMode = service.getMerchantMode();
        if (merchantMode != null && merchantMode == MERCHANT_MODE_PLATFORM) {
            order.setMerchantId(0L);
        } else {
            if (service.getMerchantId() == null) {
                // 10002 参数错误兜底（同模块既有口径，未自造错误码）
                throw new ParamException("服务未归属商户，无法确定接单商户: " + service.getId());
            }
            order.setMerchantId(service.getMerchantId());
        }
        order.setServiceId(req.serviceId());
        order.setAppointTime(req.appointTime());
        order.setAmount(amount);
        order.setTravelFee(travelFee);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(payAmount);
        order.setStatus(OrderStatus.PAY_PENDING.getValue());
        order.setConfirmStatus(0);
        order.setRemark(req.userRemark());
        order.setExtra(buildExtraJson(req));
        orderMapper.insert(order);

        // 7. 构建订单明细（从 service 冗余，原价保护）
        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setServiceId(service.getId());
        item.setServiceName(service.getName());
        item.setDuration(req.durationMinutes() != null ? req.durationMinutes() : service.getDurationMin());
        item.setPrice(service.getPrice());
        item.setQuantity(1);
        orderItemMapper.insert(item);

        // 8. 返回（payDeadline = 创建后 +15min）
        LocalDateTime payDeadline = order.getCreatedAt() != null
                ? order.getCreatedAt().plusMinutes(PAY_TIMEOUT_MINUTES)
                : LocalDateTime.now().plusMinutes(PAY_TIMEOUT_MINUTES);
        return new OrderCreateResp(
                order.getOrderNo(),
                String.valueOf(amount),
                String.valueOf(travelFee),
                String.valueOf(discountAmount),
                String.valueOf(payAmount),
                order.getStatus(),
                payDeadline);
    }

    @Override
    public OrderDetailResp detail(Long userId, String orderNo) {
        Order order = requireOwnedOrder(userId, orderNo);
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
                order.getAddressSnapshot(),
                order.getRemark(),
                order.getCancelReason(),
                order.getPayTime(),

                order.getConfirmStartTime(),
                order.getConfirmEndTime(),
order.getCreatedAt());
    }

    @Override
    public List<OrderListResp> list(Long userId, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreatedAt);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        List<Order> orders = orderMapper.selectList(wrapper);
        // O-114（08 v1.30）：批量判定已评价订单，避免逐单查询（无 N+1）
        Set<Long> reviewedOrderIds = Collections.emptySet();
        if (!orders.isEmpty()) {
            List<Long> orderIds = orders.stream().map(Order::getId).toList();
            reviewedOrderIds = reviewMapper.selectList(
                            new LambdaQueryWrapper<Review>().in(Review::getOrderId, orderIds))
                    .stream().map(Review::getOrderId).collect(Collectors.toSet());
        }
        final Set<Long> reviewedIds = reviewedOrderIds;
        return orders.stream().map(o -> {
            OrderItem item = orderItemMapper.selectOne(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, o.getId()).last("LIMIT 1"));
            return new OrderListResp(
                    o.getOrderNo(),
                    o.getStatus(),
                    OrderStatus.of(o.getStatus()).getLabel(),
                    item != null ? item.getServiceName() : null,
                    String.valueOf(o.getPayAmount()),
                    o.getAppointTime(),
                    o.getCreatedAt(),
                    reviewedIds.contains(o.getId()));
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String cancel(Long userId, String orderNo, OrderCancelReq req) {
        Order order = requireOwnedOrder(userId, orderNo);
        OrderStatus current = OrderStatus.of(order.getStatus());

        long refundAmount;
        switch (current) {
            case PAY_PENDING -> refundAmount = 0L;
            case ASSIGN_PENDING, ASSIGNED -> refundAmount = refundRuleService.quoteCancellation(order).refundAmount();
            default -> throw new BusinessException(OrderErrorCode.IN_SERVICE_CANNOT_CANCEL);
        }

        stateMachine.fire(orderNo, OrderEvent.USER_CANCEL, OperatorType.USER, userId, req.reason());

        // 回写取消信息（fire 已迁移 status，此处补充 cancel_reason / cancel_user）
        Order update = new Order();
        update.setId(order.getId());
        update.setCancelReason(req.reason());
        update.setCancelUser(OperatorType.USER.getValue());
        orderMapper.updateById(update);

        return String.valueOf(refundAmount);
    }

    @Override
    public UrgeResp urge(Long userId, String orderNo) {
        Order order = requireOwnedOrder(userId, orderNo);

        // 1. 状态域校验：仅 status ∈ [1 待接单, 3 技师出发] 可催（08 §2.7）
        int status = order.getStatus();
        if (status != OrderStatus.ASSIGN_PENDING.getValue()
                && status != OrderStatus.DEPARTED.getValue()) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID,
                    "订单当前状态不支持催单");
        }

        // 2. Redis SETNX 频控：1 次/5min（08 §2.7，key 遵 10 §5 itxinfei-onsite: 前缀，TTL 300s）
        RBucket<String> urgeLock = redissonClient.getBucket("itxinfei-onsite:order:urge:" + orderNo);
        if (!urgeLock.trySet("1", URGE_INTERVAL_SECONDS, TimeUnit.SECONDS)) {
            throw new BusinessException(SystemErrorCode.RATE_LIMIT);
        }

        // 3. 累计催单次数（RAtomicLong，TTL 24h 防无限增长）
        RAtomicLong counter = redissonClient.getAtomicLong("itxinfei-onsite:order:urge:count:" + orderNo);
        long urgeCount = counter.incrementAndGet();
        if (urgeCount == 1) {
            counter.expire(Duration.ofHours(URGE_COUNT_TTL_HOURS));
        }

        // 4. 通知 M1 Mock 留痕：订阅消息推送受理商户，已派单（2/3）同步通知技师（M2 IM 并行）。
        //    零库表写入——08 v1.18 O-43 关闭：催单非状态事件，留痕即频控 key TTL 300s 自然过期。
        return new UrgeResp((int) urgeCount, URGE_INTERVAL_SECONDS);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RefundApplyResp refundApply(Long userId, String orderNo, RefundApplyReq req) {
        Order order = requireOwnedOrder(userId, orderNo);
        OrderStatus current = OrderStatus.of(order.getStatus());
        if (current != OrderStatus.CONFIRM_PENDING && current != OrderStatus.COMPLETED
                && current != OrderStatus.SPLIT_PENDING) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID,
                    "订单当前状态不支持退款申请");
        }

        RefundQuote quote = refundRuleService.quoteAfterSales(order);

        stateMachine.fire(orderNo, OrderEvent.REFUND_APPLY, OperatorType.USER, userId, req.reason());

        OrderRefund refund = new OrderRefund();
        refund.setOrderId(order.getId());
        refund.setOrderNo(orderNo);
        refund.setRefundNo(generateRefundNo());
        refund.setRefundAmount(quote.refundAmount());
        refund.setRefundRuleId(quote.refundRuleId());
        refund.setAuditRuleId(quote.auditRuleId());
        refund.setAuditLevel(quote.auditLevel());
        refund.setRuleSnapshot(quote.ruleSnapshot());
        refund.setReason(req.reason());
        refund.setRefundType(quote.refundAmount() == order.getPayAmount() ? 1 : 2);
        refund.setStatus(0);
        orderRefundMapper.insert(refund);

        // TP_REFUND_APPLY 消息 M2 补（23 §2.2）；审核链路 9→10→11 随 M2 真实退款通道（45 C9）
        return new RefundApplyResp(refund.getRefundNo(),
                String.valueOf(quote.refundAmount()), refund.getStatus());
    }

    // ==================== 内部方法 ====================

    /** 查订单并校验用户归属（越权防护：用户 A 不看到用户 B 订单）。 */
    private Order requireOwnedOrder(Long userId, String orderNo) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        return order;
    }

    /**
     * 出行费计算（07 §2 service.travel_fee_type）。
     * type=0 免 / 1 按距离（M1 固定兜底）/ 2 固定（解析 travelFeeRule.fixedFee）。
     */
    private long calcTravelFee(ServiceItemDTO service) {
        int feeType = service.getTravelFeeType() == null ? 0 : service.getTravelFeeType();
        if (feeType == 0) {
            return 0L;
        }
        if (feeType == 2 && service.getTravelFeeRule() != null) {
            try {
                JsonNode node = objectMapper.readTree(service.getTravelFeeRule());
                if (node.has("fixedFee")) {
                    return node.get("fixedFee").asLong();
                }
            } catch (Exception ignored) {
                // JSON 解析失败走兜底
            }
        }
        return TRAVEL_FEE_FALLBACK;
    }

    /** 生成订单号：XF + yyMMdd + 6 位日序列（Redis INCR，TTL 48h）。 */
    private String generateOrderNo() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        RAtomicLong seq = redissonClient.getAtomicLong("itxinfei-onsite:order:seq:" + datePart);
        long seqVal = seq.incrementAndGet();
        if (seqVal == 1) {
            seq.expire(Duration.ofHours(48));
        }
        return "XF" + datePart + String.format("%06d", seqVal);
    }

    /** 生成退款单号：RF + yyMMdd + 6 位日序列（Redis INCR，TTL 48h）。 */
    private String generateRefundNo() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        RAtomicLong seq = redissonClient.getAtomicLong("itxinfei-onsite:refund:seq:" + datePart);
        long seqVal = seq.incrementAndGet();
        if (seqVal == 1) {
            seq.expire(Duration.ofHours(48));
        }
        return "RF" + datePart + String.format("%06d", seqVal);
    }

    /** 构建地址快照 JSON（下单时冻结，07 §2 order.address_snapshot）。 */
    private String buildAddressSnapshot(UserAddressDTO addr) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("name", addr.getName());
        node.put("mobile", addr.getMobile());
        String fullAddress = joinNonBlank(addr.getProvince(), addr.getCity(),
                addr.getDistrict(), addr.getStreet(), addr.getAddress());
        node.put("address", fullAddress);
        if (addr.getLongitude() != null) {
            node.put("longitude", addr.getLongitude().doubleValue());
        }
        if (addr.getLatitude() != null) {
            node.put("latitude", addr.getLatitude().doubleValue());
        }
        return node.toString();
    }

    /** 构建扩展字段 JSON（scene_type / hotel_name / room_no，08 行 246）。 */
    private String buildExtraJson(OrderCreateReq req) {
        if (req.sceneType() == null && req.hotelName() == null && req.roomNo() == null) {
            return null;
        }
        ObjectNode node = objectMapper.createObjectNode();
        if (req.sceneType() != null) {
            node.put("sceneType", req.sceneType());
        }
        if (req.hotelName() != null) {
            node.put("hotelName", req.hotelName());
        }
        if (req.roomNo() != null) {
            node.put("roomNo", req.roomNo());
        }
        return node.toString();
    }

    private String joinNonBlank(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p != null && !p.isBlank()) {
                sb.append(p);
            }
        }
        return sb.toString();
    }
}