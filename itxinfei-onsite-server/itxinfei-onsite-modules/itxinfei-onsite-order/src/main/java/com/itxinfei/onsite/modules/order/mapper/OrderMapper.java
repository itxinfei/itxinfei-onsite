/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：主订单 Mapper（07 §2 `order` 表）。
 */
package com.itxinfei.onsite.modules.order.mapper;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 主订单 Mapper（07 §2 `order` 表）。
 *
 * <p>归 itxinfei-onsite-order 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /** 按订单编号查询（uk_order_no 唯一）。 */
    default Order findByNo(String orderNo) {
        return selectOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
    }

    /**
     * CAS 更新状态（25 §5.1 步骤 4 乐观锁：WHERE status = 期望当前值）。
     *
     * <p>order 表无 version 列（07 §2），以当前状态值作 CAS 条件；
     * 返回 0 表示并发冲突或状态已被其他线程迁移。
     *
     * @param id         订单 ID
     * @param fromStatus 期望当前状态值
     * @param toStatus   目标状态值
     * @return 受影响行数（1=成功，0=冲突）
     */
    @Update("UPDATE `order` SET status = #{toStatus} WHERE id = #{id} AND status = #{fromStatus}")
    int casUpdateStatus(@Param("id") Long id,
                        @Param("fromStatus") Integer fromStatus,
                        @Param("toStatus") Integer toStatus);

    /** 已完成订单数（status IN 7/8/13，complete_time >= since）——工作台今日/本月单量统计。 */
    @Select("SELECT COUNT(*) FROM `order` WHERE therapist_id = #{therapistId} "
            + "AND status IN (7, 8, 13) AND complete_time >= #{since}")
    long countCompleted(@Param("therapistId") Long therapistId,
                        @Param("since") java.time.LocalDateTime since);

    /** 已完成订单实付金额合计（分，status IN 7/8/13，complete_time >= since）。 */
    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM `order` WHERE therapist_id = #{therapistId} "
            + "AND status IN (7, 8, 13) AND complete_time >= #{since}")
    long sumCompletedPayAmount(@Param("therapistId") Long therapistId,
                               @Param("since") java.time.LocalDateTime since);

    /** 进行中订单数（status IN 2/3/4/5/6，工作台待办）。 */
    @Select("SELECT COUNT(*) FROM `order` WHERE therapist_id = #{therapistId} AND status IN (2, 3, 4, 5, 6)")
    long countPending(@Param("therapistId") Long therapistId);

    /**
     * 技师自然月佣金基数累计（分，29 §4.1 档位口径：服务费+加项+加钟，不含出行费；
     * status IN 7/8/13 已完成域，complete_time >= since）。
     */
    @Select("SELECT COALESCE(SUM(pay_amount - COALESCE(travel_fee, 0)), 0) FROM `order` "
            + "WHERE therapist_id = #{therapistId} AND status IN (7, 8, 13) AND complete_time >= #{since}")
    long sumTherapistCommissionBase(@Param("therapistId") Long therapistId,
                                    @Param("since") java.time.LocalDateTime since);

    /** 累计已完成订单实付金额合计（分，status IN 7/8/13，收入概览 totalIncome）。 */
    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM `order` WHERE therapist_id = #{therapistId} "
            + "AND status IN (7, 8, 13)")
    long sumAllCompletedPayAmount(@Param("therapistId") Long therapistId);

    /** 待结算金额（分，status=8 待分账，收入概览 pendingSettle）。 */
    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM `order` WHERE therapist_id = #{therapistId} "
            + "AND status = 8")
    long sumPendingSettlePayAmount(@Param("therapistId") Long therapistId);

    // ==================== 商户端财务（08 §4.6，MerchantFinanceServiceImpl 专用）====================

    /** 商户已完成订单实付金额合计（分，status IN 7/8/13，complete_time >= since）。 */
    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM `order` WHERE merchant_id = #{merchantId} "
            + "AND status IN (7, 8, 13) AND complete_time >= #{since}")
    long sumMerchantCompletedPayAmount(@Param("merchantId") Long merchantId,
                                       @Param("since") java.time.LocalDateTime since);

    /** 商户已完成订单数（status IN 7/8/13，complete_time >= since）。 */
    @Select("SELECT COUNT(*) FROM `order` WHERE merchant_id = #{merchantId} "
            + "AND status IN (7, 8, 13) AND complete_time >= #{since}")
    long countMerchantCompleted(@Param("merchantId") Long merchantId,
                                @Param("since") java.time.LocalDateTime since);

    /** 商户累计已完成订单实付金额合计（分，status IN 7/8/13）。 */
    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM `order` WHERE merchant_id = #{merchantId} "
            + "AND status IN (7, 8, 13)")
    long sumMerchantAllCompletedPayAmount(@Param("merchantId") Long merchantId);

    /** 商户待结算金额（分，status=8 待分账）。 */
    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM `order` WHERE merchant_id = #{merchantId} "
            + "AND status = 8")
    long sumMerchantPendingSettle(@Param("merchantId") Long merchantId);

    /**
     * 商户每日收入聚合（收入趋势折线图）。
     *
     * <p>返回列：stat_date（DATE）/ income（分）/ order_count；仅统计已完成订单（status IN 7/8/13）。
     */
    @Select("SELECT DATE(complete_time) AS stat_date, COALESCE(SUM(pay_amount), 0) AS income, "
            + "COUNT(*) AS order_count FROM `order` WHERE merchant_id = #{merchantId} "
            + "AND status IN (7, 8, 13) AND complete_time >= #{since} "
            + "GROUP BY DATE(complete_time) ORDER BY stat_date")
    List<Map<String, Object>> dailyMerchantIncome(@Param("merchantId") Long merchantId,
                                                  @Param("since") java.time.LocalDateTime since);
}
