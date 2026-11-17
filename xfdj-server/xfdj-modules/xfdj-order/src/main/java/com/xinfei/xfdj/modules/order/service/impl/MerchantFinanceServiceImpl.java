/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：商户端财务对账服务实现（08 §4.6）。
 */
package com.xinfei.xfdj.modules.order.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinfei.xfdj.modules.order.dto.MerchantFinanceEntryResp;
import com.xinfei.xfdj.modules.order.dto.MerchantFinanceSummaryResp;
import com.xinfei.xfdj.modules.order.dto.MerchantIncomeTrendResp;
import com.xinfei.xfdj.modules.order.dto.MerchantSettlementResp;
import com.xinfei.xfdj.modules.order.entity.Order;
import com.xinfei.xfdj.modules.order.entity.OrderItem;
import com.xinfei.xfdj.modules.order.entity.SplitRecord;
import com.xinfei.xfdj.modules.order.enums.OrderStatus;
import com.xinfei.xfdj.modules.order.mapper.OrderItemMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderMapper;
import com.xinfei.xfdj.modules.order.mapper.SplitRecordMapper;
import com.xinfei.xfdj.modules.order.service.MerchantFinanceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 商户端财务对账服务实现（08 §4.6）。
 *
 * <p>数据源=order / order_item / split_record，所有查询以 merchantId 隔离；
 * 金额一律分制 String 出参（13 规约）；结算单按 29 §5 T+1 分账视图投影 split_record。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantFinanceServiceImpl implements MerchantFinanceService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final SplitRecordMapper splitRecordMapper;

    @Override
    public MerchantFinanceSummaryResp summary(Long merchantId) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        long todayIncome = orderMapper.sumMerchantCompletedPayAmount(merchantId, todayStart);
        long monthIncome = orderMapper.sumMerchantCompletedPayAmount(merchantId, monthStart);
        long totalIncome = orderMapper.sumMerchantAllCompletedPayAmount(merchantId);
        long todayOrders = orderMapper.countMerchantCompleted(merchantId, todayStart);
        long monthOrders = orderMapper.countMerchantCompleted(merchantId, monthStart);
        long pendingSettle = orderMapper.sumMerchantPendingSettle(merchantId);

        // 已结算=split_record 分账成功(is_split_done=2) 的商户所得合计
        long settledAmount = sumSettledMerchantAmount(merchantId);

        return new MerchantFinanceSummaryResp(
                String.valueOf(todayIncome),
                String.valueOf(monthIncome),
                String.valueOf(totalIncome),
                todayOrders,
                monthOrders,
                String.valueOf(pendingSettle),
                String.valueOf(settledAmount));
    }

    @Override
    public List<MerchantSettlementResp> settlements(Long merchantId) {
        // 1. 取商户全部订单（order_no → order 映射）
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getMerchantId, merchantId));
        if (orders.isEmpty()) {
            return List.of();
        }
        Map<String, Order> orderByNo = orders.stream()
                .collect(Collectors.toMap(Order::getOrderNo, o -> o));

        // 2. 按 order_no 批量查 split_record
        List<SplitRecord> splits = splitRecordMapper.selectList(
                new LambdaQueryWrapper<SplitRecord>()
                        .in(SplitRecord::getOrderNo, orderByNo.keySet())
                        .orderByDesc(SplitRecord::getCreatedAt));
        if (splits.isEmpty()) {
            return List.of();
        }

        // 3. 批量查 order_item 回填 serviceName
        Set<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toSet());
        Map<Long, String> serviceNameByOrderId = orderItemMapper.selectList(
                        new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, orderIds))
                .stream()
                .collect(Collectors.toMap(OrderItem::getOrderId,
                        oi -> oi.getServiceName() == null ? "" : oi.getServiceName(),
                        (a, b) -> a));

        // 4. 投影
        return splits.stream().map(s -> {
            Order order = orderByNo.get(s.getOrderNo());
            String serviceName = order != null
                    ? serviceNameByOrderId.getOrDefault(order.getId(), null) : null;
            // 结算状态：is_split_done=2 已结算 / 其余待结算
            int settleStatus = s.getIsSplitDone() != null && s.getIsSplitDone() == 2 ? 1 : 0;
            return new MerchantSettlementResp(
                    String.valueOf(s.getId()),
                    s.getOrderNo(),
                    serviceName,
                    String.valueOf(s.getPaidAmount()),
                    String.valueOf(s.getPlatformAmount()),
                    String.valueOf(s.getMerchantAmount() == null ? 0L : s.getMerchantAmount()),
                    settleStatus,
                    s.getSettleTime());
        }).toList();
    }

    @Override
    public List<MerchantFinanceEntryResp> entries(Long merchantId) {
        // M1 从 order 投影：已完成→收入 / 已退款→退款
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getMerchantId, merchantId)
                        .in(Order::getStatus, List.of(
                                OrderStatus.COMPLETED.getValue(),
                                OrderStatus.SPLIT_PENDING.getValue(),
                                OrderStatus.REFUNDED.getValue(),
                                OrderStatus.SPLIT_DONE.getValue()))
                        .orderByDesc(Order::getCreatedAt));

        List<MerchantFinanceEntryResp> result = new ArrayList<>();
        for (Order order : orders) {
            if (order.getStatus() == OrderStatus.REFUNDED.getValue()) {
                // 已退款 → 退款支出
                result.add(new MerchantFinanceEntryResp(
                        String.valueOf(order.getId()),
                        3, "退款",
                        String.valueOf(-Math.abs(order.getPayAmount() == null ? 0L : order.getPayAmount())),
                        order.getOrderNo(),
                        order.getCancelReason(),
                        order.getUpdatedAt() != null ? order.getUpdatedAt() : order.getCreatedAt()));
            } else {
                // 已完成(7/8/13) → 订单收入
                result.add(new MerchantFinanceEntryResp(
                        String.valueOf(order.getId()),
                        1, "订单收入",
                        String.valueOf(order.getPayAmount() == null ? 0L : order.getPayAmount()),
                        order.getOrderNo(),
                        null,
                        order.getCompleteTime() != null ? order.getCompleteTime() : order.getCreatedAt()));
            }
        }
        return result;
    }

    @Override
    public List<MerchantIncomeTrendResp> incomeTrend(Long merchantId, Integer days) {
        int period = days == null || days < 1 ? 7 : Math.min(days, 90);
        LocalDateTime since = LocalDate.now().minusDays(period - 1L).atStartOfDay();

        List<Map<String, Object>> rows = orderMapper.dailyMerchantIncome(merchantId, since);
        return rows.stream()
                .map(row -> new MerchantIncomeTrendResp(
                        String.valueOf(row.get("stat_date")),
                        String.valueOf(numberValue(row.get("income"))),
                        numberValue(row.get("order_count"))))
                .toList();
    }

    // ==================== 内部方法 ====================

    /** 已结算金额=sum(merchant_amount) where is_split_done=2 且订单归属本商户。 */
    private long sumSettledMerchantAmount(Long merchantId) {
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getMerchantId, merchantId)
                        .select(Order::getOrderNo));
        if (orders.isEmpty()) {
            return 0L;
        }
        Set<String> orderNos = orders.stream().map(Order::getOrderNo).collect(Collectors.toSet());
        List<SplitRecord> splits = splitRecordMapper.selectList(
                new LambdaQueryWrapper<SplitRecord>()
                        .in(SplitRecord::getOrderNo, orderNos)
                        .eq(SplitRecord::getIsSplitDone, 2));
        return splits.stream()
                .mapToLong(s -> s.getMerchantAmount() == null ? 0L : s.getMerchantAmount())
                .sum();
    }

    /** 聚合结果数值化（覆盖 Long / BigDecimal / Integer）。 */
    private long numberValue(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }
}