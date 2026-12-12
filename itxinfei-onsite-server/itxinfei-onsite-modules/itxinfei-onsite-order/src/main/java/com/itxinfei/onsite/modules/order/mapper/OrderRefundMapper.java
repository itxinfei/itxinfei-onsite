/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：退款单 Mapper（07 §2 `order_refund` 表）。
 */
package com.itxinfei.onsite.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.order.entity.OrderRefund;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 退款单 Mapper（07 §2 `order_refund` 表）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface OrderRefundMapper extends BaseMapper<OrderRefund> {

    /**
     * 统计用户处理中的退款单数（PIPL account-deactivate 前置校验，O-65）。
     *
     * <p>关联 order 表按 user_id 过滤；status IN (0 申请 / 1 审核通过 / 2 打款中) 为处理中，
     * 3 已成功 / 4 已驳回不计（07 §2 order_refund）。
     *
     * @param userId 用户 ID
     * @return 处理中退款单数
     */
    @Select("SELECT COUNT(*) FROM order_refund r INNER JOIN `order` o ON r.order_id = o.id "
            + "WHERE o.user_id = #{userId} AND r.status IN (0, 1, 2)")
    long countProcessingByUserId(@Param("userId") Long userId);

    @Select("SELECT COALESCE(SUM(refund_amount), 0) FROM order_refund "
            + "WHERE order_id = #{orderId} AND status = 3")
    long sumSucceededAmount(@Param("orderId") Long orderId);
}