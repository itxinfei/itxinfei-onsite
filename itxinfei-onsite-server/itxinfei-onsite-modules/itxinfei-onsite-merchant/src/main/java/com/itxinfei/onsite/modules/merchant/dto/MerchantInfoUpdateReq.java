/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户信息编辑请求（08 §4.7 PUT /api/v1/merchant/info）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 商户信息编辑请求（08 §4.7 PUT /api/v1/merchant/info）。
 *
 * <p>全量更新语义：所有字段可选，null 表示不修改。
 * 商户名称/法人身份证等强身份字段变更需运营重新审核（M2 审批流，M1 直接生效）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantInfoUpdateReq(
        @Size(max = 128, message = "商户名称长度不能超过 128")
        String merchantName,

        @Size(max = 512, message = "logo URL 长度不能超过 512")
        String logo,

        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String mobile,

        @Size(max = 32, message = "联系人长度不能超过 32")
        String contactName,

        @Size(max = 32, message = "省份长度不能超过 32")
        String province,

        @Size(max = 32, message = "城市名长度不能超过 32")
        String cityName,

        @Size(max = 32, message = "区县长度不能超过 32")
        String district,

        @Size(max = 256, message = "门店地址长度不能超过 256")
        String address,

        @DecimalMin(value = "-180.000000", message = "经度取值非法")
        @DecimalMax(value = "180.000000", message = "经度取值非法")
        BigDecimal longitude,

        @DecimalMin(value = "-90.000000", message = "纬度取值非法")
        @DecimalMax(value = "90.000000", message = "纬度取值非法")
        BigDecimal latitude,

        @Size(max = 2000, message = "简介长度不能超过 2000")
        String intro,

        @Size(max = 64, message = "营业时间长度不能超过 64")
        String businessHours
) {
}