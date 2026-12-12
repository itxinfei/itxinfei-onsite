/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户地址契约 DTO（13 §16.1：api = 接口 + DTO）。
 */
package com.itxinfei.onsite.modules.user.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 用户地址契约 DTO（13 §16.1：api = 接口 + DTO）。
 *
 * <p>{@code UserApi#getAddressById} 跨模块载体（order 模块下单取地址快照）；
 * 字段投影自 07 §2 {@code user_address} 表，实体仍归 itxinfei-onsite-user 模块内部。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
public class UserAddressDTO {

    /** 地址 ID（雪花）。 */
    private Long id;

    /** 所属用户 ID。 */
    private Long userId;

    /** 联系人。 */
    private String name;

    /** 联系电话。 */
    private String mobile;

    /** 省。 */
    private String province;

    /** 市。 */
    private String city;

    /** 区。 */
    private String district;

    /** 街道。 */
    private String street;

    /** 详细地址。 */
    private String address;

    /** 经度。 */
    private BigDecimal longitude;

    /** 纬度。 */
    private BigDecimal latitude;

    /** 是否默认地址：0 否 / 1 是。 */
    private Integer isDefault;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
