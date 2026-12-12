/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端履约轨迹聚合响应（08 §2.7 `GET /api/v1/user/order/{orderNo}/track`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * C 端履约轨迹聚合响应（08 §2.7 `GET /api/v1/user/order/{orderNo}/track`）。
 *
 * @param orderNo         订单编号
 * @param status          订单状态值（25 §1.1）
 * @param therapist       技师摘要（未派单为 null）
 * @param tracks          轨迹点列表（按时间升序）
 * @param currentLocation 技师当前位置（M1 取轨迹末点非空坐标；M2 实时位置上报后切换）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OrderTrackResp(

        String orderNo,

        Integer status,

        TherapistBrief therapist,

        List<TrackPointResp> tracks,

        Location currentLocation
) {

    /**
     * 技师摘要（PIPL：mobile 库内已脱敏存储，直接出参）。
     *
     * @param id         技师 ID（String 出参，10 §2）
     * @param name       姓名
     * @param avatar     头像
     * @param mobileMask 脱敏手机号（138****1234）
     */
    public record TherapistBrief(
            String id,
            String name,
            String avatar,
            String mobileMask
    ) {
    }

    /** 地理坐标。 */
    public record Location(
            BigDecimal longitude,
            BigDecimal latitude
    ) {
    }
}