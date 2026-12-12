/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户子账号实体（07 §4 `merchant_staff` 表，店长/前台/财务）。
 */
package com.itxinfei.onsite.modules.merchant.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 商户子账号实体（07 §4 `merchant_staff` 表，店长/前台/财务）。
 *
 * <p>商户端登录主体（08 §4.1 merchant/auth/login）；表无 `deleted` 列，不继承 {@code BasePO}，
 * 以 `status`（1 正常 / 0 禁用）承载软状态。uk_merchant_mobile(merchant_id, mobile) 唯一。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("merchant_staff")
public class MerchantStaff {

    /** 子账号 ID（雪花，应用侧生成；商户端 Sa-Token loginId）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属商户 ID。 */
    private Long merchantId;

    /** 姓名。 */
    private String name;

    /** 手机号（同商户下唯一）。 */
    private String mobile;

    /** 角色：1 店长 / 2 前台 / 3 财务。 */
    private Integer role;

    /** 密码哈希（O-113：BCrypt round=10，与 admin 侧一致；26 §1.2）。 */
    private String passwordHash;

    /** 状态：1 正常 / 0 禁用。 */
    private Integer status;

    /** 最近登录时间。 */
    private LocalDateTime lastLoginAt;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}