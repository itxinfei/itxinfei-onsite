/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营管理员实体（07 §2 sys_user 表）。
 */
package com.itxinfei.onsite.modules.admin.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 运营管理员实体（07 §2 {@code sys_user} 表）。
 *
 * <p>sys_* 表无 deleted 列，不继承 BasePO（13 §2）。password_hash 存 BCrypt 摘要（S1-2 接入）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("sys_user")
public class SysUser {

    /** 管理员 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 登录用户名（唯一）。 */
    private String username;

    /** 密码摘要（BCrypt）。 */
    private String passwordHash;

    /** 真实姓名。 */
    private String realName;

    /** 手机号。 */
    private String mobile;

    /** 邮箱。 */
    private String email;

    /** 状态：0 禁用 / 1 启用。 */
    private Integer status;

    /** 最后登录时间。 */
    private LocalDateTime lastLoginAt;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}