/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：退款单实体（07 §2 `order_refund` 表，行 573-589）。
 */
package com.itxinfei.onsite.modules.order.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 退款单实体（07 §2 `order_refund` 表，行 573-589）。
 *
 * <p>表无 `deleted` 列，不继承 {@code BasePO}；退款单生命周期由 {@code status} 承载：
 * 0 申请 / 1 审核通过 / 2 打款中 / 3 退款成功 / 4 驳回。
 *
 * <p>M1：申请即落库（status=0），审核链路 9→10→11 随 M2 真实退款通道（45 矩阵 C9 行）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("order_refund")
public class OrderRefund {

    /** 退款单 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单 ID。 */
    private Long orderId;

    /** 订单编号（冗余）。 */
    private String orderNo;

    /** 退款单号。 */
    private String refundNo;

    /** 退款金额（分）。 */
    private Long refundAmount;

    /** 退款原因。 */
    private String reason;

    /** 退款类型：1 全额 / 2 部分。 */
    private Integer refundType;

    /** 状态：0 申请 / 1 审核通过 / 2 打款中 / 3 退款成功 / 4 驳回。 */
    private Integer status;

    /** 审核人（运营账号）。 */
    private String auditUser;

    /** 申请时适用的时间退款规则 ID；售后全退等不适用时间规则时为 NULL。 */
    private Long refundRuleId;

    /** 申请时适用的金额审批规则 ID。 */
    private Long auditRuleId;

    /** 申请时审批等级快照：0 自动 / 1 L1 / 2 L2 / 3 运营主管。 */
    private Integer auditLevel;

    /** 申请时规则快照 JSON；规则热更新不影响存量退款单。 */
    private String ruleSnapshot;

    /** 第三方退款流水号。 */
    private String thirdRefundNo;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}