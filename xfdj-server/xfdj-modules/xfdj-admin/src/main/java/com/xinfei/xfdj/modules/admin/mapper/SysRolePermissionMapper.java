package com.xinfei.xfdj.modules.admin.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.admin.entity.SysRolePermission;

/**
 * 角色-权限关联 Mapper（07 §2 {@code sys_role_permission} 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface SysRolePermissionMapper extends BaseMapper<SysRolePermission> {
}