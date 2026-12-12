/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师收入服务实现（08 §3.7）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.IncomeEntryResp;
import com.itxinfei.onsite.modules.order.dto.IncomeSummaryResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.service.TherapistIncomeService;

/**
 * 技师收入服务实现（08 §3.7）。
 *
 * <p>收入口径 M1 简化：已完成订单（status IN 7/8/13）实付金额合计，未扣平台抽佣
 * （M1 无分账实体 split_record；M2 接分账流水后改为技师实收，留痕）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class TherapistIncomeServiceImpl implements TherapistIncomeService {

    private static final DateTimeFormatter DATETIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 已完成订单状态集合（7 已完成 / 8 待分账 / 13 已分账）。 */
    private static final List<Integer> COMPLETED_STATUSES = List.of(7, 8, 13);

    private final OrderMapper orderMapper;

    public TherapistIncomeServiceImpl(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    @Override
    public IncomeSummaryResp getSummary(Long therapistId) {
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        long monthIncome = orderMapper.sumCompletedPayAmount(therapistId, monthStart);
        long totalIncome = orderMapper.sumAllCompletedPayAmount(therapistId);
        long pendingSettle = orderMapper.sumPendingSettlePayAmount(therapistId);
        return new IncomeSummaryResp(
                String.valueOf(monthIncome),
                String.valueOf(totalIncome),
                String.valueOf(pendingSettle)
        );
    }

    @Override
    public PageResult<IncomeEntryResp> getEntries(Long therapistId, int page, int pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getTherapistId, therapistId)
                .in(Order::getStatus, COMPLETED_STATUSES)
                .orderByDesc(Order::getCompleteTime);
        Page<Order> result = orderMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<IncomeEntryResp> list = result.getRecords().stream()
                .map(o -> new IncomeEntryResp(
                        o.getOrderNo(),
                        String.valueOf(o.getPayAmount()),
                        // M1 固定订单收入类型；M2 接分账后补充抽佣扣除等（留痕）
                        "ORDER_INCOME",
                        o.getCompleteTime() != null ? o.getCompleteTime().format(DATETIME_FMT) : null))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }
}