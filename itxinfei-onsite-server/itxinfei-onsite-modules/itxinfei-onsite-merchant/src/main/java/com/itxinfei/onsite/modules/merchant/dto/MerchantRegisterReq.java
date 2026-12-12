/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户入驻申请请求（08 §4.1 POST /api/v1/merchant/auth/register）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 商户入驻申请请求（08 §4.1 POST /api/v1/merchant/auth/register）。
 *
 * <p>merchantType=1 个体（经营者身份证）/ 2 企业（营业执照必填，05 §A1）。
 * idCard M1 明文传输存储，M2 接密钥中心走 AES 加密（26 §3）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantRegisterReq(
        @NotNull(message = "商户类型不能为空")
        @Min(value = 1, message = "商户类型取值非法")
        @Max(value = 2, message = "商户类型取值非法")
        Integer merchantType,

        @NotBlank(message = "商户名称不能为空")
        @Size(max = 128, message = "商户名称长度不能超过 128")
        String name,

        @NotBlank(message = "联系电话不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String contactPhone,

        @NotBlank(message = "身份证号不能为空")
        @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$",
                message = "身份证号格式不正确")
        String idCard,

        /** 营业执照图片 URL；企业商户(merchantType=2)必填，Service 层校验。 */
        @Size(max = 512, message = "营业执照图片 URL 长度不能超过 512")
        String businessLicense,

        @NotNull(message = "城市不能为空")
        @Min(value = 1, message = "城市 ID 取值非法")
        Integer cityId,

        /** 城市名冗余（merchant.city_name NOT NULL，前端选城市时带回）。 */
        @NotBlank(message = "城市名不能为空")
        @Size(max = 32, message = "城市名长度不能超过 32")
        String cityName,

        @Size(max = 256, message = "门店地址长度不能超过 256")
        String address,

        @DecimalMin(value = "-180.000000", message = "经度取值非法")
        @DecimalMax(value = "180.000000", message = "经度取值非法")
        BigDecimal longitude,

        @DecimalMin(value = "-90.000000", message = "纬度取值非法")
        @DecimalMax(value = "90.000000", message = "纬度取值非法")
        BigDecimal latitude,

        @Size(max = 2000, message = "简介长度不能超过 2000")
        String intro
) {
}