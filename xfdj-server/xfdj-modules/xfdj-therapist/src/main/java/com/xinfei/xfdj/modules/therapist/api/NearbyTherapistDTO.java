package com.xinfei.xfdj.modules.therapist.api;

import java.math.BigDecimal;

/**
 * 附近技师 DTO（Redis GEO 召回结果，跨模块契约载体）。
 *
 * @param therapistId  技师 ID
 * @param name         技师姓名
 * @param distance     距离（km，Redis GEOSEARCH 返回）
 * @param onlineStatus 运行态：0 离线 / 1 空闲 / 2 服务中 / 3 忙碌
 * @param level        等级：1 新人 / 2 资深 / 3 专家 / 4 金牌
 * @author xfdj
 * @since 1.0.0
 */
public record NearbyTherapistDTO(

        Long therapistId,

        String name,

        BigDecimal distance,

        Integer onlineStatus,

        Integer level
) {
}