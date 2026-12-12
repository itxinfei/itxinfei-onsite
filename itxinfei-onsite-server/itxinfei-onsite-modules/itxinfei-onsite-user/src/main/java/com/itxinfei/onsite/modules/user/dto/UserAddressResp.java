/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：地址视图对象（08 §2.9 地址簿出参）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.math.BigDecimal;

/**
 * 地址视图对象（08 §2.9 地址簿出参）。
 *
 * <p>ID 转 String（AGENTS §3.8，前端精度安全）。
 *
 * @param id        地址 ID
 * @param name      联系人
 * @param mobile    联系电话
 * @param province  省
 * @param city      市
 * @param district  区
 * @param street    街道
 * @param address   详细地址
 * @param longitude 经度
 * @param latitude  纬度
 * @param isDefault 是否默认地址
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record UserAddressResp(

        String id,

        String name,

        String mobile,

        String province,

        String city,

        String district,

        String street,

        String address,

        BigDecimal longitude,

        BigDecimal latitude,

        Integer isDefault
) {
}
