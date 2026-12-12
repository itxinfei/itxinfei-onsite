/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：主订单实体（07 §2 `order` 表）。
 */
package com.itxinfei.onsite.modules.order.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 主订单实体（07 §2 `order` 表）。
 *
 * <p>金额字段一律 BIGINT 分制（07 头部约定）；address_snapshot / extra 为 JSON 列，
 * 实体侧以 String 承载（M1 简化，M2 视需要切 TypeHandler，同 catalog 模块处理方式）。
 *
 * <p>status 对应 {@link com.itxinfei.onsite.modules.order.enums.OrderStatus} 十四态；
 * confirm_status 为 G9 验收子态（0/1/2/3，25 §1.2），不占 status 值。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("`order`")
public class Order {

    /** 订单 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单编号（唯一，XF+yymmdd+seq）。 */
    private String orderNo;

    /** 下单用户 ID。 */
    private Long userId;

    /** 冗余收件人。 */
    private String userName;

    /** 冗余手机号（一期明文+出参脱敏，05 §7；二期加密迁移见 26 §9）。 */
    private String userMobile;

    /** 用户地址 ID。 */
    private Long addressId;

    /** 地址快照 JSON（地址/联系人/电话，下单时冻结）。 */
    private String addressSnapshot;

    /** 指定技师（可选，用户下单时选择）。 */
    private Long therapistId;

    /** 接单商户（从 service.merchant_id 冗余；平台项目填 0，派单时确定）。 */
    private Long merchantId;

    /** 主服务项目 ID。 */
    private Long serviceId;

    /** 预约时间。 */
    private LocalDateTime appointTime;

    /** 订单金额（分，项目原价）。 */
    private Long amount;

    /** 出行费（分）。 */
    private Long travelFee;

    /** 优惠抵扣（分）。 */
    private Long discountAmount;

    /** 实付金额（分，amount+travelFee-discountAmount）。 */
    private Long payAmount;

    /** 状态机值（0-13，25 §1.1）。 */
    private Integer status;

    /** 支付完成时间。 */
    private LocalDateTime payTime;

    /** 第三方支付流水号（幂等键）。 */
    private String payNo;

    /** 服务结束时间（技师 complete）。 */
    private LocalDateTime fulfillTime;

    /** 订单完成时间（confirm-end / 超时通过）。 */
    private LocalDateTime completeTime;

    /** G9 验收确认状态：0 未确认 / 1 用户确认中 / 2 用户已确认 / 3 超时默认通过。 */
    private Integer confirmStatus;

    /** G9 用户发起验收确认时间。 */
    private LocalDateTime confirmStartTime;

    /** G9 用户完成验收确认时间。 */
    private LocalDateTime confirmEndTime;

    /** 取消原因。 */
    private String cancelReason;

    /** 取消发起方：1 用户 / 2 商户 / 3 系统。 */
    private Integer cancelUser;

    /** 用户备注。 */
    private String remark;

    /** 扩展字段 JSON（scene_type / hotel_name / room_no 等，08 §2.5）。 */
    private String extra;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}