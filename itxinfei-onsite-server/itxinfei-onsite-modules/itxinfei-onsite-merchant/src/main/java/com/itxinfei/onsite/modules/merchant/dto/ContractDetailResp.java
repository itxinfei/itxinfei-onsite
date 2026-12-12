/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户合同详情响应（08 §5.30 B11 contract，PII 不出参）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商户合同详情响应（08 §5.30 B11：合同编号/甲乙方 · 签约+生效+到期日期 ·
 * 抽佣比例快照 + 出行费/券补贴/平台补贴承担方 · 签署状态）。
 *
 * <p>PII 列（party_b_id_card/party_b_phone）密文不出参（19 数据分级）；
 * 快照不可变（08 §5.30：status=1 后修改走续签，新版本+新合同号）。
 *
 * @param contractId            合同 ID
 * @param contractNo            合同编号（XF-CT-YYYYMMDD-NNN）
 * @param contractVersion       合同版本号
 * @param partyAName            甲方名称（平台运营主体）
 * @param partyBName            乙方名称（商户全称）
 * @param platformRateSnapshot  平台抽佣比例快照（0-1 小数）
 * @param travelFeeBearer       出行费承担方（0/1/2）
 * @param couponSubsidyBearer   券补贴承担方（0/1/2）
 * @param platformSubsidyBearer 平台补贴承担方（0/1）
 * @param radiusKm              接单半径 KM
 * @param contractStartAt       生效时间（签约日期口径）
 * @param contractEndAt         到期时间
 * @param signatureUrl          电子签章文件 URL（未签署为 null；M1 Mock 前缀 mock-mss://）
 * @param signatureTime         签署完成时间
 * @param signedBy              签章操作人
 * @param status                状态（0 草稿 / 1 生效 / 2 待续签 / 3 到期 / 4 解约）
 * @param terminationReason     解约原因（仅 status=4）
 * @param createdAt             创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ContractDetailResp(
        String contractId,
        String contractNo,
        Integer contractVersion,
        String partyAName,
        String partyBName,
        BigDecimal platformRateSnapshot,
        Integer travelFeeBearer,
        Integer couponSubsidyBearer,
        Integer platformSubsidyBearer,
        BigDecimal radiusKm,
        LocalDateTime contractStartAt,
        LocalDateTime contractEndAt,
        String signatureUrl,
        LocalDateTime signatureTime,
        String signedBy,
        Integer status,
        String terminationReason,
        LocalDateTime createdAt
) {
}
