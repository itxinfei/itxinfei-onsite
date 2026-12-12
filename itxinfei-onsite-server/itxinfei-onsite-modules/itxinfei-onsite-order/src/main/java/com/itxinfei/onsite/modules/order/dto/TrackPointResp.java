/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：履约轨迹点响应（08 §4.5 `GET /api/v1/merchant/order/{orderNo}/track`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 履约轨迹点响应（08 §4.5 `GET /api/v1/merchant/order/{orderNo}/track`）。
 *
 * @param eventType     事件类型：0 已接单 / 1 出发 / 2 到达 / 3 开始 / 4 结束 / 5 异常 / 9 报警
 * @param eventTypeLabel 事件中文
 * @param longitude     经度
 * @param latitude      纬度
 * @param snapshotImage 凭证图片
 * @param createdAt     记录时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TrackPointResp(

        Integer eventType,

        String eventTypeLabel,

        BigDecimal longitude,

        BigDecimal latitude,

        String snapshotImage,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}