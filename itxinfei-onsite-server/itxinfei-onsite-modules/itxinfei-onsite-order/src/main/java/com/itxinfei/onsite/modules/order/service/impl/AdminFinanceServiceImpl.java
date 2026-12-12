/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端财务管理服务实现（08 §5.7）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.AdminFinanceDashboardResp;
import com.itxinfei.onsite.modules.order.dto.AdminPaymentResp;
import com.itxinfei.onsite.modules.order.dto.AdminPlatformIncomeResp;
import com.itxinfei.onsite.modules.order.dto.AdminSplitResp;
import com.itxinfei.onsite.modules.order.entity.PayRecord;
import com.itxinfei.onsite.modules.order.entity.SplitRecord;
import com.itxinfei.onsite.modules.order.mapper.AdminFinanceStatMapper;
import com.itxinfei.onsite.modules.order.mapper.PayRecordMapper;
import com.itxinfei.onsite.modules.order.mapper.SplitRecordMapper;
import com.itxinfei.onsite.modules.order.service.AdminFinanceService;

import lombok.RequiredArgsConstructor;

/**
 * 运营端财务管理服务实现（08 §5.7）。
 *
 * <p>列表按 07 表列投影（金额分制 String、Long ID String）；
 * 聚合统计走 AdminFinanceStatMapper 静态 SQL（无外部参数、无 SELECT *）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class AdminFinanceServiceImpl implements AdminFinanceService {

    private final PayRecordMapper payRecordMapper;
    private final SplitRecordMapper splitRecordMapper;
    private final AdminFinanceStatMapper adminFinanceStatMapper;

    @Override
    public AdminFinanceDashboardResp dashboard() {
        return new AdminFinanceDashboardResp(
                String.valueOf(adminFinanceStatMapper.todayGmv()),
                adminFinanceStatMapper.todayOrderCount(),
                adminFinanceStatMapper.pendingRefundCount(),
                String.valueOf(adminFinanceStatMapper.totalPlatformIncome()));
    }

    @Override
    public PageResult<AdminPaymentResp> payments(Integer payStatus, int page, int pageSize) {
        LambdaQueryWrapper<PayRecord> wrapper = new LambdaQueryWrapper<PayRecord>()
                .eq(payStatus != null, PayRecord::getPayStatus, payStatus)
                .orderByDesc(PayRecord::getCreatedAt);
        Page<PayRecord> result = payRecordMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<AdminPaymentResp> list = result.getRecords().stream()
                .map(p -> new AdminPaymentResp(
                        String.valueOf(p.getId()), p.getPayNo(), p.getOrderNo(),
                        String.valueOf(p.getPayAmount()), p.getPayType(), p.getPayStatus(),
                        p.getThirdPayNo(), p.getPaidAt(), p.getCreatedAt()))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    public PageResult<AdminSplitResp> splits(Integer isSplitDone, int page, int pageSize) {
        return querySplits(isSplitDone, page, pageSize);
    }

    @Override
    public PageResult<AdminSplitResp> settlements(int page, int pageSize) {
        // 29 §5 T+1 结算口径：分账成功（is_split_done=2）即结算单，07 无独立 settlement 表
        return querySplits(2, page, pageSize);
    }

    @Override
    public List<AdminPlatformIncomeResp> platformIncome() {
        return adminFinanceStatMapper.dailyIncome().stream()
                .map(row -> new AdminPlatformIncomeResp(
                        String.valueOf(row.get("stat_date")),
                        amountString(row.get("platform_amount")),
                        amountString(row.get("merchant_amount")),
                        amountString(row.get("therapist_amount")),
                        numberValue(row.get("order_count"))))
                .toList();
    }

    /** 分账记录分页查询（settlements 复用，避免重复逻辑）。 */
    private PageResult<AdminSplitResp> querySplits(Integer isSplitDone, int page, int pageSize) {
        LambdaQueryWrapper<SplitRecord> wrapper = new LambdaQueryWrapper<SplitRecord>()
                .eq(isSplitDone != null, SplitRecord::getIsSplitDone, isSplitDone)
                .orderByDesc(SplitRecord::getCreatedAt);
        Page<SplitRecord> result = splitRecordMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<AdminSplitResp> list = result.getRecords().stream()
                .map(this::toSplitResp)
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    /** 实体 → 分账记录视图（金额分制 String、ID String）。 */
    private AdminSplitResp toSplitResp(SplitRecord s) {
        return new AdminSplitResp(
                String.valueOf(s.getId()), s.getOrderNo(),
                String.valueOf(s.getPaidAmount()), String.valueOf(s.getServiceAmount()),
                String.valueOf(s.getPlatformAmount()), s.getPlatformRate(),
                String.valueOf(s.getMerchantAmount()), String.valueOf(s.getTherapistAmount()),
                String.valueOf(s.getTravelFeeShare()), s.getChannelCode(),
                s.getIsSplitDone(), s.getSettleTime(), s.getCreatedAt());
    }

    /** 聚合结果（BigDecimal/Long）转分制整数字符串。 */
    private String amountString(Object value) {
        return value == null ? "0" : String.valueOf(numberValue(value));
    }

    /** 聚合结果数值化（覆盖 Long / BigDecimal / Integer）。 */
    private long numberValue(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }
}
