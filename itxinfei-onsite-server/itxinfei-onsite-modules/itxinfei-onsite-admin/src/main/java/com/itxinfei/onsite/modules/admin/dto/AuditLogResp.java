/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：操作审计日志项（08 §5.11 GET /api/v1/admin/sys/log/audit）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 操作审计日志项（08 §5.11 GET /api/v1/admin/sys/log/audit）。
 *
 * <p>operatorId/targetId 出参序列化为 String（10 §2）；operator_type：1 运营/2 商户/3 技师。
 * M1 仅回传 audit_log 本表字段，操作人姓名跨域富化（商户/技师）待 M2 经 Api 补。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AuditLogResp(
        String id,
        Integer operatorType,
        String operatorId,
        String action,
        String targetType,
        String targetId,
        String ip,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}