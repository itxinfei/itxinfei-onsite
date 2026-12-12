/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户赋能数据服务实现（08 §5.29 G19，M1 只读聚合）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;
import com.itxinfei.onsite.modules.merchant.api.MerchantApi;
import com.itxinfei.onsite.modules.merchant.api.dto.MerchantDTO;
import com.itxinfei.onsite.modules.order.dto.BusinessReportResp;
import com.itxinfei.onsite.modules.order.dto.CustomerRetentionItem;
import com.itxinfei.onsite.modules.order.dto.CustomerRetentionResp;
import com.itxinfei.onsite.modules.order.dto.MerchantScheduleConfigResp;
import com.itxinfei.onsite.modules.order.dto.PricingSuggestReq;
import com.itxinfei.onsite.modules.order.dto.PricingSuggestResp;
import com.itxinfei.onsite.modules.order.dto.RatingTrendItem;
import com.itxinfei.onsite.modules.order.dto.SuggestPriceItem;
import com.itxinfei.onsite.modules.order.dto.TechnicianPerfItem;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderTrack;
import com.itxinfei.onsite.modules.order.entity.Review;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderTrackMapper;
import com.itxinfei.onsite.modules.order.mapper.ReviewMapper;
import com.itxinfei.onsite.modules.order.service.AdminMerchantEmpowerService;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;

/**
 * 运营端商户赋能数据服务实现（08 §5.29 G19，M1 只读聚合，不新增表）。
 *
 * <p>M1 聚合口径（详见各 DTO javadoc）：
 * <ul>
 *   <li>schedule-config：完成单（status 7）+ order_track 到达点（event=2）+ 评价低分占比；</li>
 *   <li>customer-retention：近 180 天已支付订单，90 天老客基数 / 30-90 天流失风险；</li>
 *   <li>pricing-suggest：城市在架均价（CatalogApi）× 90%–110%（M1 固定带）+ 供需比；</li>
 *   <li>business-report：GMV=ΣpayAmount + 低分占比（M1 投诉率口径）+ 按日评分趋势。</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class AdminMerchantEmpowerServiceImpl implements AdminMerchantEmpowerService {

    /** order_track.event_type=2 到达（07 order_track 事件枚举）。 */
    private static final int TRACK_EVENT_ARRIVE = 2;

    /** 低分阈值：overallRating ≤ 2 计投诉（M1 口径）。 */
    private static final int LOW_RATING_THRESHOLD = 2;

    /** schedule-config 技师明细返回上限（M1）。 */
    private static final int TECH_LIST_LIMIT = 50;

    /** customer-retention 流失明细返回上限（M1）。 */
    private static final int RETENTION_DETAIL_LIMIT = 100;

    /** pricing-suggest 商户在架项上限（M1）。 */
    private static final int MERCHANT_ITEM_LIMIT = 20;

    /** pricing-suggest 城市均价样本上限（M1）。 */
    private static final int CITY_ITEM_LIMIT = 500;

    /** 老客窗口（天）：90 天基数 / 30 天未下单流失风险。 */
    private static final int RETENTION_BASE_DAYS = 90;
    private static final int RETENTION_RISK_DAYS = 30;
    private static final int RETENTION_SCAN_DAYS = 180;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final OrderMapper orderMapper;
    private final OrderTrackMapper orderTrackMapper;
    private final ReviewMapper reviewMapper;
    private final CatalogApi catalogApi;
    private final TherapistApi therapistApi;
    private final MerchantApi merchantApi;

    public AdminMerchantEmpowerServiceImpl(OrderMapper orderMapper, OrderTrackMapper orderTrackMapper,
                                           ReviewMapper reviewMapper, CatalogApi catalogApi,
                                           TherapistApi therapistApi, MerchantApi merchantApi) {
        this.orderMapper = orderMapper;
        this.orderTrackMapper = orderTrackMapper;
        this.reviewMapper = reviewMapper;
        this.catalogApi = catalogApi;
        this.therapistApi = therapistApi;
        this.merchantApi = merchantApi;
    }

    @Override
    public MerchantScheduleConfigResp scheduleConfig(Long merchantId, String period) {
        requireMerchant(merchantId);
        String normalized = normalizePeriod(period);
        LocalDateTime since = periodSince(normalized);

        // 历史全部技师（有过完成单的去重技师）
        List<Order> allCompleted = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .eq(Order::getStatus, OrderStatus.COMPLETED.getValue())
                .select(Order::getTherapistId));
        Set<Long> allTechIds = allCompleted.stream().map(Order::getTherapistId)
                .filter(Objects::nonNull).collect(Collectors.toCollection(LinkedHashSet::new));

        // 周期内完成单（准时率/完成单数）
        List<Order> periodOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .eq(Order::getStatus, OrderStatus.COMPLETED.getValue())
                .ge(Order::getCompleteTime, since)
                .select(Order::getId, Order::getTherapistId, Order::getAppointTime, Order::getCompleteTime));
        Map<Long, List<Order>> byTech = periodOrders.stream()
                .filter(o -> o.getTherapistId() != null)
                .collect(Collectors.groupingBy(Order::getTherapistId));

        // 周期内到达留痕（event=2，每单取首个）
        Map<Long, LocalDateTime> arriveByOrder = new HashMap<>();
        if (!periodOrders.isEmpty()) {
            List<OrderTrack> arrives = orderTrackMapper.selectList(new LambdaQueryWrapper<OrderTrack>()
                    .eq(OrderTrack::getEventType, TRACK_EVENT_ARRIVE)
                    .in(OrderTrack::getOrderId, periodOrders.stream().map(Order::getId).toList())
                    .orderByAsc(OrderTrack::getCreatedAt)
                    .select(OrderTrack::getOrderId, OrderTrack::getCreatedAt));
            for (OrderTrack t : arrives) {
                arriveByOrder.putIfAbsent(t.getOrderId(), t.getCreatedAt());
            }
        }

        // 周期技师评价（得分/低分占比）
        Map<Long, List<Integer>> ratingsByTech = new HashMap<>();
        if (!byTech.isEmpty()) {
            List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                    .in(Review::getTherapistId, byTech.keySet())
                    .ge(Review::getCreatedAt, since)
                    .select(Review::getTherapistId, Review::getOverallRating));
            for (Review r : reviews) {
                if (r.getOverallRating() != null) {
                    ratingsByTech.computeIfAbsent(r.getTherapistId(), k -> new ArrayList<>())
                            .add(r.getOverallRating());
                }
            }
        }

        List<TechnicianPerfItem> items = new ArrayList<>();
        for (Map.Entry<Long, List<Order>> e : byTech.entrySet()) {
            if (items.size() >= TECH_LIST_LIMIT) {
                break;
            }
            List<Order> orders = e.getValue();
            int appointable = (int) orders.stream().filter(o -> o.getAppointTime() != null).count();
            int onTime = (int) orders.stream().filter(o -> o.getAppointTime() != null
                    && arriveByOrder.get(o.getId()) != null
                    && !arriveByOrder.get(o.getId()).isAfter(o.getAppointTime())).count();
            List<Integer> ratings = ratingsByTech.getOrDefault(e.getKey(), List.of());
            items.add(new TechnicianPerfItem(String.valueOf(e.getKey()), therapistName(e.getKey()),
                    orders.size(),
                    avgOf(ratings, 1),
                    appointable > 0 ? rate(onTime, appointable, 4) : null,
                    ratings.isEmpty() ? BigDecimal.ZERO.setScale(4)
                            : rate((int) ratings.stream().filter(v -> v <= LOW_RATING_THRESHOLD).count(),
                                    ratings.size(), 4)));
        }
        items.sort((a, b) -> b.completedOrders() - a.completedOrders());
        BigDecimal attendance = allTechIds.isEmpty() ? null : rate(byTech.size(), allTechIds.size(), 4);
        return new MerchantScheduleConfigResp(String.valueOf(merchantId), normalized,
                allTechIds.size(), byTech.size(), attendance, items);
    }

    @Override
    public CustomerRetentionResp customerRetention(Long merchantId) {
        requireMerchant(merchantId);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sinceBase = now.minusDays(RETENTION_BASE_DAYS);
        LocalDateTime sinceRisk = now.minusDays(RETENTION_RISK_DAYS);

        // 近 180 天已支付订单（90 天基数 + 流失判定余量）
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .isNotNull(Order::getPayTime)
                .ge(Order::getCreatedAt, now.minusDays(RETENTION_SCAN_DAYS))
                .select(Order::getUserId, Order::getOrderNo, Order::getPayTime));

        // userId → 最近支付时间 + 该订单号
        Map<Long, LocalDateTime> lastPay = new HashMap<>();
        Map<Long, String> lastOrderNo = new HashMap<>();
        for (Order o : orders) {
            if (o.getUserId() == null || o.getPayTime() == null) {
                continue;
            }
            LocalDateTime prev = lastPay.get(o.getUserId());
            if (prev == null || o.getPayTime().isAfter(prev)) {
                lastPay.put(o.getUserId(), o.getPayTime());
                lastOrderNo.put(o.getUserId(), o.getOrderNo());
            }
        }

        int existing = (int) lastPay.values().stream().filter(t -> !t.isBefore(sinceBase)).count();
        List<CustomerRetentionItem> details = new ArrayList<>();
        for (Map.Entry<Long, LocalDateTime> e : lastPay.entrySet()) {
            LocalDateTime last = e.getValue();
            // 老客（最近支付在 90 天内）且 30 天未下单（最近支付在 30 天前）
            if (last.isBefore(sinceBase) || !last.isBefore(sinceRisk)) {
                continue;
            }
            details.add(new CustomerRetentionItem(String.valueOf(e.getKey()), lastOrderNo.get(e.getKey()),
                    last.format(DATE_FMT), (int) ChronoUnit.DAYS.between(last, now)));
        }
        details.sort((a, b) -> Integer.compare(b.daysSinceLastOrder(), a.daysSinceLastOrder()));
        if (details.size() > RETENTION_DETAIL_LIMIT) {
            details = new ArrayList<>(details.subList(0, RETENTION_DETAIL_LIMIT));
        }
        return new CustomerRetentionResp(String.valueOf(merchantId), existing, details.size(),
                existing > 0 ? rate(details.size(), existing, 4) : BigDecimal.ZERO.setScale(4),
                null, details);
    }

    @Override
    public PricingSuggestResp pricingSuggest(Long merchantId, PricingSuggestReq req) {
        MerchantDTO merchant = requireMerchant(merchantId);

        // 城市在架均价（分）
        List<ServiceItemDTO> cityItems = catalogApi.listOnSale(merchant.getCityId(), null, CITY_ITEM_LIMIT);
        long cityAvgFen = cityItems.stream()
                .mapToLong(i -> i.getPrice() == null ? 0L : i.getPrice())
                .sum() / Math.max(cityItems.size(), 1);

        // 商户在架项（serviceId 指定时过滤）
        List<ServiceItemDTO> merchantItems = catalogApi.listOnSale(null, merchantId, MERCHANT_ITEM_LIMIT);
        if (req != null && req.serviceId() != null) {
            merchantItems = merchantItems.stream()
                    .filter(i -> req.serviceId().equals(i.getId())).toList();
            if (merchantItems.isEmpty()) {
                throw new ParamException("服务项不存在或已下架");
            }
        }

        // 自身评分（商户技师近 30 天评价均值）
        LocalDateTime since30 = LocalDateTime.now().minusDays(30);
        List<Order> recentOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .ge(Order::getCreatedAt, since30)
                .select(Order::getTherapistId));
        Set<Long> techIds = recentOrders.stream().map(Order::getTherapistId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        BigDecimal merchantRating = BigDecimal.ZERO.setScale(2);
        if (!techIds.isEmpty()) {
            List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                    .in(Review::getTherapistId, techIds)
                    .ge(Review::getCreatedAt, since30)
                    .select(Review::getOverallRating));
            merchantRating = avgOf(ratingsOf(reviews), 2);
        }

        // 供需比 = 城市在册技师数 / 商户近 7 天订单数
        List<Long> cityTechs = therapistApi.listIdsByCity(merchant.getCityId());
        Long last7d = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .ge(Order::getCreatedAt, LocalDateTime.now().minusDays(7)));
        BigDecimal supplyDemand = BigDecimal.valueOf(cityTechs == null ? 0 : cityTechs.size())
                .divide(BigDecimal.valueOf(Math.max(last7d == null ? 0L : last7d, 1L)), 2, RoundingMode.HALF_UP);

        // 建议区间 = 城市均价 × 90%–110%（M1 固定带，M2 随评分/供需加权）
        boolean hasBase = cityAvgFen > 0;
        List<SuggestPriceItem> items = new ArrayList<>();
        for (ServiceItemDTO item : merchantItems) {
            items.add(new SuggestPriceItem(String.valueOf(item.getId()), item.getName(),
                    item.getPrice() == null ? null : String.valueOf(item.getPrice()),
                    hasBase ? String.valueOf(cityAvgFen * 9 / 10) : null,
                    hasBase ? String.valueOf(cityAvgFen * 11 / 10) : null));
        }
        return new PricingSuggestResp(String.valueOf(merchantId),
                merchant.getCityId() == null ? null : String.valueOf(merchant.getCityId()),
                String.valueOf(cityAvgFen), merchantRating, supplyDemand, items);
    }

    @Override
    public BusinessReportResp businessReport(Long merchantId, Integer days) {
        requireMerchant(merchantId);
        int d = days == null || days <= 0 ? 30 : Math.min(days, 90);
        LocalDateTime since = LocalDateTime.now().minusDays(d);

        // 已支付订单（GMV 口径：ΣpayAmount）
        List<Order> paidOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .ge(Order::getPayTime, since)
                .select(Order::getPayAmount));
        long gmvFen = paidOrders.stream()
                .mapToLong(o -> o.getPayAmount() == null ? 0L : o.getPayAmount()).sum();

        // 周期订单（全状态：订单数口径 + 技师集合）
        List<Order> periodOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .ge(Order::getCreatedAt, since)
                .select(Order::getId, Order::getTherapistId));
        Set<Long> techIds = periodOrders.stream().map(Order::getTherapistId)
                .filter(Objects::nonNull).collect(Collectors.toSet());

        List<Integer> ratings = new ArrayList<>();
        Map<LocalDate, List<Integer>> byDay = new TreeMap<>();
        if (!techIds.isEmpty()) {
            List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                    .in(Review::getTherapistId, techIds)
                    .ge(Review::getCreatedAt, since)
                    .select(Review::getOverallRating, Review::getCreatedAt));
            for (Review r : reviews) {
                if (r.getOverallRating() == null || r.getCreatedAt() == null) {
                    continue;
                }
                ratings.add(r.getOverallRating());
                byDay.computeIfAbsent(r.getCreatedAt().toLocalDate(), k -> new ArrayList<>())
                        .add(r.getOverallRating());
            }
        }

        BigDecimal complaintRate = ratings.isEmpty() ? BigDecimal.ZERO.setScale(4)
                : rate((int) ratings.stream().filter(v -> v <= LOW_RATING_THRESHOLD).count(), ratings.size(), 4);
        List<RatingTrendItem> trend = byDay.entrySet().stream()
                .map(e -> new RatingTrendItem(e.getKey().format(DATE_FMT), avgOf(e.getValue(), 2), e.getValue().size()))
                .toList();
        return new BusinessReportResp(String.valueOf(merchantId), d, String.valueOf(gmvFen),
                periodOrders.size(),
                periodOrders.isEmpty() ? "0" : String.valueOf(gmvFen / periodOrders.size()),
                complaintRate,
                ratings.isEmpty() ? BigDecimal.ZERO.setScale(2) : avgOf(ratings, 2),
                trend);
    }

    // ===== 内部方法 =====

    private MerchantDTO requireMerchant(Long merchantId) {
        MerchantDTO merchant = merchantApi.getById(merchantId);
        if (merchant == null) {
            throw new ParamException("商户不存在");
        }
        return merchant;
    }

    private String therapistName(Long therapistId) {
        TherapistDTO therapist = therapistApi.getById(therapistId);
        return therapist == null ? null : therapist.getName();
    }

    private String normalizePeriod(String period) {
        if (period == null) {
            return "month";
        }
        return switch (period) {
            case "day", "week" -> period;
            default -> "month";
        };
    }

    private LocalDateTime periodSince(String period) {
        return switch (period) {
            case "day" -> LocalDateTime.now().minusDays(1);
            case "week" -> LocalDateTime.now().minusDays(7);
            default -> LocalDateTime.now().minusDays(30);
        };
    }

    private static List<Integer> ratingsOf(List<Review> reviews) {
        return reviews.stream().map(Review::getOverallRating).filter(Objects::nonNull).toList();
    }

    private static BigDecimal avgOf(List<Integer> values, int scale) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO.setScale(scale);
        }
        double avg = values.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        return BigDecimal.valueOf(avg).setScale(scale, RoundingMode.HALF_UP);
    }

    private static BigDecimal rate(int part, int total, int scale) {
        if (total <= 0) {
            return BigDecimal.ZERO.setScale(scale);
        }
        return BigDecimal.valueOf(part).divide(BigDecimal.valueOf(total), scale, RoundingMode.HALF_UP);
    }
}
