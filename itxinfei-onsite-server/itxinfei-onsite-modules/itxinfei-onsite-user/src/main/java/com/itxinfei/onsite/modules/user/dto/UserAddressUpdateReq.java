/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：编辑地址请求（08 §2.9 地址簿 PUT {id}，部分更新）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

/**
 * 编辑地址请求（08 §2.9 地址簿 PUT {id}，部分更新）。
 *
 * <p>仅更新非空字段；{@code isDefault=true} 时触发 G5 原子取消原默认 + 本条置默认。
 *
 * @param name       联系人
 * @param mobile     联系电话
 * @param province   省
 * @param city       市
 * @param district   区
 * @param street     街道
 * @param address    详细地址
 * @param longitude  经度（-180~180）
 * @param latitude   纬度（-90~90）
 * @param isDefault  是否设为默认地址
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record UserAddressUpdateReq(

        @Size(max = 32) String name,

        @Size(max = 20) String mobile,

        @Size(max = 32) String province,

        @Size(max = 32) String city,

        @Size(max = 32) String district,

        @Size(max = 32) String street,

        @Size(max = 256) String address,

        @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude,

        @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,

        Boolean isDefault
) {
}
