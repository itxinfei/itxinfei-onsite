/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户-角色关联实体（07 §2 sys_user_role 表）。
 */
package com.itxinfei.onsite.modules.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 用户-角色关联实体（07 §2 {@code sys_user_role} 表）。
 *
 * <p>sys_* 表无 deleted 列，不继承 BasePO（13 §2）；本表无时间列。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("sys_user_role")
public class SysUserRole {

    /** 关联 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 管理员 ID。 */
    private Long userId;

    /** 角色 ID。 */
    private Long roleId;
}