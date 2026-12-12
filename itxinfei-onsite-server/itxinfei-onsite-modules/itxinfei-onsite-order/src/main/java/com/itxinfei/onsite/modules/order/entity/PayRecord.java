/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：支付交易记录实体（07 §2.6 pay_record 表）。
 */
package com.itxinfei.onsite.modules.order.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 支付交易记录实体（07 §2.6 {@code pay_record} 表）。
 *
 * <p>pay_status：0 待支付 / 1 支付中 / 2 成功 / 3 失败 / 4 关闭；
 * third_callback 为 JSON 列，实体侧以 String 承载（M1 简化）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("pay_record")
public class PayRecord {

    /** 记录 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 本地支付流水号。 */
    private String payNo;

    /** 订单编号。 */
    private String orderNo;

    /** 支付金额（分）。 */
    private Long payAmount;

    /** 支付类型：1 微信支付（07 §2.6，平台不自建钱包）。 */
    private Integer payType;

    /** 支付状态：0 待支付 / 1 支付中 / 2 成功 / 3 失败 / 4 关闭。 */
    private Integer payStatus;

    /** 第三方（微信）流水号。 */
    private String thirdPayNo;

    /** 支付回调原文 JSON。 */
    private String thirdCallback;

    /** 支付完成时间。 */
    private LocalDateTime paidAt;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}
