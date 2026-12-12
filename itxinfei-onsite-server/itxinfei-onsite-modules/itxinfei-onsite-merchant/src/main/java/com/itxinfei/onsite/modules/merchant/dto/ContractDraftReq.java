/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：生成签约草稿请求（08 §5.30 B11 contract/draft，body 可空）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import java.math.BigDecimal;

/**
 * 生成签约草稿请求（08 §5.30 B11；POST body 可空，全空走默认条款）。
 *
 * <p>M1 口径：合同条款由运营生成草稿时提交（抽佣唯一真源=commission_tier_rule，
 * 快照值缺省取一档 50%）；合同编号 XF-CT-YYYYMMDD-NNN 自动生成，不接受传入。
 *
 * @param platformRate        平台抽佣比例快照（0-1 小数，如 0.50；可空默认 0.50）
 * @param travelFeeBearer     出行费承担方（0 商户 / 1 用户 / 2 平台；可空默认 0）
 * @param couponSubsidyBearer 券补贴承担方（0 平台 / 1 商户 / 2 按品类；可空默认 0）
 * @param platformSubsidyBearer 平台补贴承担方（0 平台 / 1 商户；可空默认 0）
 * @param radiusKm            接单半径 KM（可空默认 5.0）
 * @param contractDays        合同期限天数（可空默认 365，首次签约=入驻通过日+1年）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ContractDraftReq(
        BigDecimal platformRate,
        Integer travelFeeBearer,
        Integer couponSubsidyBearer,
        Integer platformSubsidyBearer,
        BigDecimal radiusKm,
        Integer contractDays
) {
}
