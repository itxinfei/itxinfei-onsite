/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：派单视角订单列表项（08 §3.4 技师端指派列表 / 抢单池 / §4.4 商户订单列表）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 派单视角订单列表项（08 §3.4 技师端指派列表 / 抢单池 / §4.4 商户订单列表）。
 *
 * <p>区别于 C 端 {@link OrderListResp}：派单视角需展示服务地址摘要、预约时间、
 * 技师/商户归属等派单决策信息。
 *
 * @param orderNo    订单编号
 * @param status     状态值
 * @param statusLabel 状态中文
 * @param serviceName 服务项目名（冗余展示，M1 暂不回填——跨模块查询留 Week6+）
 * @param address    服务地址摘要（从 address_snapshot 提取）
 * @param appointTime 预约时间
 * @param payAmount  实付金额（分）
 * @param therapistId 技师 ID（已派单时）
 * @param createdAt  创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record DispatchOrderResp(

        String orderNo,

        Integer status,

        String statusLabel,

        String serviceName,

        String address,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime appointTime,

        @JsonSerialize(using = ToStringSerializer.class)
        Long payAmount,

        @JsonSerialize(using = ToStringSerializer.class)
        Long therapistId,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}