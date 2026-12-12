/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：附近技师响应（Redis GEO 召回，08 §4.4 派单辅助 · 11 Week5 任务 3）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 附近技师响应（Redis GEO 召回，08 §4.4 派单辅助 · 11 Week5 任务 3）。
 *
 * @param therapistId 技师 ID
 * @param name        技师姓名
 * @param distance    距离（km，Redis GEOSEARCH 返回）
 * @param onlineStatus 运行态：0 离线 / 1 空闲 / 2 服务中 / 3 忙碌
 * @param level       等级：1 新人 / 2 资深 / 3 专家 / 4 金牌
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record NearbyTherapistResp(

        @JsonSerialize(using = ToStringSerializer.class)
        Long therapistId,

        String name,

        BigDecimal distance,

        Integer onlineStatus,

        Integer level
) {
}