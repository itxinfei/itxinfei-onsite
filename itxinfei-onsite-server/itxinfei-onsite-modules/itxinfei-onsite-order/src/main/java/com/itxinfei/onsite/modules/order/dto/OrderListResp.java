/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：我的订单列表项响应（08 §2.5 `GET /api/v1/user/order/list`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 我的订单列表项响应（08 §2.5 `GET /api/v1/user/order/list`）。
 *
 * @param orderNo     订单编号
 * @param status      状态值（0-13）
 * @param statusLabel 状态中文
 * @param serviceName 项目名
 * @param payAmount   实付金额（分，String）
 * @param appointTime 预约时间
 * @param createdAt    创建时间
 * @param reviewed     是否已提交评价（v1.30 新增，O-114；查 review.order_id 批量判定，无 N+1）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OrderListResp(

        String orderNo,

        Integer status,

        String statusLabel,

        String serviceName,

        String payAmount,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime appointTime,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt,

        Boolean reviewed
) {
}