/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：合同版本历史项（08 §5.30 B11 contract/versions）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import java.time.LocalDateTime;

/**
 * 合同版本历史项（08 §5.30 B11：合同变更全量快照 · 每版本不可变 · 含版本号+签署时间）。
 *
 * @param contractNo       合同编号（每版本独立，XF-CT-YYYYMMDD-NNN）
 * @param contractVersion  版本号
 * @param status           状态（0 草稿 / 1 生效 / 2 待续签 / 3 到期 / 4 解约）
 * @param contractStartAt  生效时间
 * @param contractEndAt    到期时间
 * @param signatureTime    签署时间（未签署为 null）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ContractVersionItem(
        String contractNo,
        Integer contractVersion,
        Integer status,
        LocalDateTime contractStartAt,
        LocalDateTime contractEndAt,
        LocalDateTime signatureTime
) {
}
