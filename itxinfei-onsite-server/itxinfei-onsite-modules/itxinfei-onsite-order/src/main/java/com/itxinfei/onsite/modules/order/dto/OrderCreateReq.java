/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：创建订单请求（08 §2.5 `POST /api/v1/user/order/create`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 创建订单请求（08 §2.5 `POST /api/v1/user/order/create`）。
 *
 * <p>酒店场景（sceneType=2）hotelName / roomNo 必填（08 行 246）。
 *
 * @param serviceId       服务项目 ID
 * @param therapistId     指定技师 ID（可选）
 * @param appointTime     预约时间（须为未来时间）
 * @param addressId       用户地址 ID
 * @param userRemark      用户备注（可选）
 * @param couponId        优惠券 ID（可选）
 * @param durationMinutes 时长分钟（可选，从 service.durations 档位中选）
 * @param sceneType       服务场景（可选：1 家庭/2 酒店/3 写字楼/4 医院/5 其他）
 * @param hotelName       酒店名（sceneType=2 必填）
 * @param roomNo          房间号（sceneType=2 必填）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OrderCreateReq(

        @NotNull Long serviceId,

        Long therapistId,

        @NotNull @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime appointTime,

        @NotNull Long addressId,

        @Size(max = 512) String userRemark,

        Long couponId,

        Integer durationMinutes,

        Integer sceneType,

        @Size(max = 64) String hotelName,

        @Size(max = 32) String roomNo
) {
}