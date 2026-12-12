/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：履约轨迹实体（07 §2 `order_track` 表）。
 */
package com.itxinfei.onsite.modules.order.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 履约轨迹实体（07 §2 `order_track` 表）。
 *
 * <p>承载 GPS 坐标 + 状态节点 + 拍照凭证；event_type 语义：
 * 0 已接单 / 1 出发 / 2 到达 / 3 开始 / 4 结束 / 5 异常上报 / 9 报警态（G2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("order_track")
public class OrderTrack {

    /** 轨迹 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单 ID。 */
    private Long orderId;

    /** 事件类型：0 已接单 / 1 出发 / 2 到达 / 3 开始 / 4 结束 / 5 异常上报 / 9 报警态。 */
    private Integer eventType;

    /** 经度。 */
    private BigDecimal longitude;

    /** 纬度。 */
    private BigDecimal latitude;

    /** 凭证图片 URL。 */
    private String snapshotImage;

    /** 扩展字段 JSON。 */
    private String extra;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}