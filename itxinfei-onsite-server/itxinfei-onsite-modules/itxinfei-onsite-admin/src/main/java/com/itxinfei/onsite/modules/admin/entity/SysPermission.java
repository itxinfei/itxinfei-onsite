/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：权限点实体（07 §2 sys_permission 表）。
 */
package com.itxinfei.onsite.modules.admin.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 权限点实体（07 §2 {@code sys_permission} 表）。
 *
 * <p>sys_* 表无 deleted 列，不继承 BasePO（13 §2）；本表仅 created_at，无 updated_at。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("sys_permission")
public class SysPermission {

    /** 权限 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 父权限 ID（0=根）。 */
    private Long parentId;

    /** 权限编码（order:list/therapist:audit 等）。 */
    private String permCode;

    /** 权限名。 */
    private String permName;

    /** 前端路由/接口 path。 */
    private String path;

    /** HTTP 方法（GET/POST 等）。 */
    private String method;

    /** 类型：1 菜单 / 2 按钮 / 3 接口。 */
    private Integer type;

    /** 排序。 */
    private Integer sortOrder;

    /** 是否启用：0 否 / 1 是。 */
    private Integer isActive;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}