/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户信息响应（08 §4.7 GET /api/v1/merchant/info）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商户信息响应（08 §4.7 GET /api/v1/merchant/info）。
 *
 * <p>不含 legalIdCardNo 等敏感字段（19 隐私合规最小必要原则）。
 *
 * @param id            商户 ID（转 String）
 * @param merchantName  商户名称
 * @param merchantType  类型：1 个体 / 2 企业
 * @param logo          logo URL
 * @param mobile        联系电话
 * @param contactName   联系人
 * @param province      省份
 * @param cityId        城市 ID
 * @param cityName      城市名
 * @param district      区县
 * @param address       门店地址
 * @param longitude     经度
 * @param latitude      纬度
 * @param intro         简介
 * @param businessHours 营业时间
 * @param avgRating     综合评分
 * @param status        状态：0 待审核 / 1 正常 / 2 冻结
 * @param auditRemark   审核备注
 * @param joinedAt      入驻时间
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantInfoResp(
        String id,
        String merchantName,
        Integer merchantType,
        String logo,
        String mobile,
        String contactName,
        String province,
        Integer cityId,
        String cityName,
        String district,
        String address,
        BigDecimal longitude,
        BigDecimal latitude,
        String intro,
        String businessHours,
        BigDecimal avgRating,
        Integer status,
        String auditRemark,
        LocalDateTime joinedAt
) {
}