/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单服务项明细实体（07 §2 `order_item` 表）。
 */
package com.itxinfei.onsite.modules.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 订单服务项明细实体（07 §2 `order_item` 表）。
 *
 * <p>下单时从 service 冗余项目名/时长/价格，保证历史订单不受项目改价影响
 * （下架原价保护，11 Week3）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("order_item")
public class OrderItem {

    /** 明细 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单 ID。 */
    private Long orderId;

    /** 服务项目 ID。 */
    private Long serviceId;

    /** 项目名（冗余，下单时冻结）。 */
    private String serviceName;

    /** 时长（分钟）。 */
    private Integer duration;

    /** 价格（分，下单时冻结）。 */
    private Long price;

    /** 数量（默认 1）。 */
    private Integer quantity;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private java.time.LocalDateTime createdAt;
}