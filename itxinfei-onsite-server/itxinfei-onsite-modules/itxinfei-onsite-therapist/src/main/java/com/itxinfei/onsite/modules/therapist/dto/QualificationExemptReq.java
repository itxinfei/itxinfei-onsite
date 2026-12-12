/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：资质临时豁免请求（08 §5.4 B12 qualification/exempt）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

/**
 * 技师资质到期临时豁免请求（08 §5.4 B12：运营强制恢复上线技师 · 最长 7 天 · 一次性）。
 *
 * @param therapistId 技师 ID
 * @param qualType    资质类型（1 健康证 / 2 技能证 / 3 身份证 / 4 培训合格）
 * @param days        豁免天数（1-7，可空默认 7；超限钳制 7）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record QualificationExemptReq(
        String therapistId,
        Integer qualType,
        Integer days
) {
}
