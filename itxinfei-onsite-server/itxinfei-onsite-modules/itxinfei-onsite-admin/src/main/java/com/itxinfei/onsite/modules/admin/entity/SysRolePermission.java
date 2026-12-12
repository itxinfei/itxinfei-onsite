/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：角色-权限关联实体（07 §2 sys_role_permission 表）。
 */
package com.itxinfei.onsite.modules.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 角色-权限关联实体（07 §2 {@code sys_role_permission} 表）。
 *
 * <p>sys_* 表无 deleted 列，不继承 BasePO（13 §2）；本表无时间列。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("sys_role_permission")
public class SysRolePermission {

    /** 关联 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 角色 ID。 */
    private Long roleId;

    /** 权限 ID。 */
    private Long permissionId;
}