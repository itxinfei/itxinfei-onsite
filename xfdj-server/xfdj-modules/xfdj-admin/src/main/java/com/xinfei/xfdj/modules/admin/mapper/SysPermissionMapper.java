package com.xinfei.xfdj.modules.admin.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.admin.entity.SysPermission;

/**
 * 权限点 Mapper（07 §2 {@code sys_permission} 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {
}