/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：资质到期预警项（08 §5.4 B12 qualification/expiring）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.time.LocalDate;

/**
 * 技师资质到期预警项（08 §5.4 B12：按剩余天数 30/15/7/3/0 五档预警）。
 *
 * <p>前置条件 audit_status=1（已通过审核）；level 档位：剩余天数 ≤0→0（含已过期）、
 * ≤3→3、≤7→7、≤15→15、其余→30；排序剩余天数升序（08 契约）。
 *
 * @param qualificationId 资质记录 ID
 * @param therapistId     技师 ID
 * @param therapistName   技师姓名
 * @param cityId          城市 ID
 * @param qualType        资质类型（1 健康证 / 2 技能证 / 3 身份证 / 4 培训合格）
 * @param certNo          证件编号
 * @param validUntil      有效期至（含当日）
 * @param remainingDays   剩余天数（负数=已过期天数）
 * @param level           预警档位（30/15/7/3/0）
 * @param status          技师状态（0 待审核 / 1 上岗 / 2 休息 / 3 下线 / 4 冻结，07）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record QualificationExpiringItem(
        String qualificationId,
        String therapistId,
        String therapistName,
        Integer cityId,
        Integer qualType,
        String certNo,
        LocalDate validUntil,
        Integer remainingDays,
        Integer level,
        Integer status
) {
}
