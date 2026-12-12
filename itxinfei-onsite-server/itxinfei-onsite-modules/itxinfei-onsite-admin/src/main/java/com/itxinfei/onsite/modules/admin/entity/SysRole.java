/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：角色实体（07 §2 sys_role 表）。
 */
package com.itxinfei.onsite.modules.admin.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 角色实体（07 §2 {@code sys_role} 表）。
 *
 * <p>sys_* 表无 deleted 列，不继承 BasePO（13 §2）；本表仅 created_at，无 updated_at。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("sys_role")
public class SysRole {

    /** 角色 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 角色编码（SUPER_ADMIN/FINANCE/CS）。 */
    private String roleCode;

    /** 角色名。 */
    private String roleName;

    /** 是否内置（不可删）：0 否 / 1 是。 */
    private Integer isSystem;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}