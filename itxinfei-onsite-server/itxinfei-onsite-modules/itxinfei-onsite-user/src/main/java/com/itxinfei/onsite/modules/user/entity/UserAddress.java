/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户服务地址实体（07 §2 user_address 表）。
 */
package com.itxinfei.onsite.modules.user.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户服务地址实体（07 §2 {@code user_address} 表）。
 *
 * <p>归 itxinfei-onsite-user 模块所有；地址簿上限为应用层约束（07 表注「每用户上限 10 条」，
 * 经 {@code ConfigService.getInt("user.address_max_count")} 读取，35 §3.15）。
 *
 * <p>注意：{@code user_address} 表**无 {@code deleted} 逻辑删除列**，故不继承 BasePO，
 * 时间列单独映射；删除走物理删除。默认地址唯一由 {@code uk_user_default} 保证。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("user_address")
public class UserAddress {

    /** 地址 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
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

    /** 经度（DECIMAL(10,6)）。 */
    private BigDecimal longitude;

    /** 纬度（DECIMAL(10,6)）。 */
    private BigDecimal latitude;

    /** 是否默认地址：0 否 / 1 是（uk_user_default 每用户最多一条默认）。 */
    private Integer isDefault;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}
