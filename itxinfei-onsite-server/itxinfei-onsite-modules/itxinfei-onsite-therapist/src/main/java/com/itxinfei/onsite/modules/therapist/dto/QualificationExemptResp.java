/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：资质临时豁免响应（08 §5.4 B12 qualification/exempt）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.time.LocalDateTime;

/**
 * 技师资质到期临时豁免响应（08 §5.4 B12：最长 7 天 · 一次性 · audit_log 留痕）。
 *
 * <p>豁免期内每日扫描（QualificationExpiryJob）跳过该技师下线处置；
 * 豁免到期重新进入过期处置（08 ⑤）。
 *
 * @param therapistId 技师 ID
 * @param qualType    资质类型
 * @param exemptUntil 豁免截止时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record QualificationExemptResp(
        String therapistId,
        Integer qualType,
        LocalDateTime exemptUntil
) {
}
