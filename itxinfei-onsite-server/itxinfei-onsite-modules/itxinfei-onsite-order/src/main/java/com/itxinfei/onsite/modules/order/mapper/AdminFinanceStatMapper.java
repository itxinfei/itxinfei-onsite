/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端财务统计 Mapper（08 §5.7 聚合口径；纯统计，无实体绑定）。
 */
package com.itxinfei.onsite.modules.order.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 运营端财务统计 Mapper（08 §5.7 聚合口径；纯统计，无实体绑定）。
 *
 * <p>统计字段严格取自 07 已有表列（order.pay_amount / split_record.platform_amount
 * / merchant_amount / therapist_amount / order_refund.status），不引用 33 叙述性
 * `settlement` 表（07 全库无此表，AGENTS §3.2 禁发明表）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface AdminFinanceStatMapper {

    /** 今日 GMV（今日支付成功订单实付合计，分；40 §124「今日 GMV」KPI）。 */
    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM `order` "
            + "WHERE pay_time >= CURDATE() AND status NOT IN (0, 12)")
    long todayGmv();

    /** 今日订单数（按创建时间，40 §124 工作台口径）。 */
    @Select("SELECT COUNT(*) FROM `order` WHERE created_at >= CURDATE()")
    long todayOrderCount();

    /** 待审退款单数（status=0，07 §2 order_refund）。 */
    @Select("SELECT COUNT(*) FROM order_refund WHERE status = 0")
    long pendingRefundCount();

    /** 平台累计收入（split_record.platform_amount 合计，分）。 */
    @Select("SELECT COALESCE(SUM(platform_amount), 0) FROM split_record")
    long totalPlatformIncome();

    /** 平台收入报表按日聚合（08 §5.7 platform-income，字段投影自 07 §2.5 split_record 列）。 */
    @Select("SELECT DATE_FORMAT(created_at, '%Y-%m-%d') AS stat_date, "
            + "COALESCE(SUM(platform_amount), 0) AS platform_amount, "
            + "COALESCE(SUM(merchant_amount), 0) AS merchant_amount, "
            + "COALESCE(SUM(therapist_amount), 0) AS therapist_amount, "
            + "COUNT(*) AS order_count FROM split_record "
            + "GROUP BY DATE_FORMAT(created_at, '%Y-%m-%d') ORDER BY stat_date DESC")
    List<Map<String, Object>> dailyIncome();
}
