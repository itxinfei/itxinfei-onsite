/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：角色 Mapper（07 §2 sys_role 表）。
 */
package com.itxinfei.xfdj.modules.admin.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.xfdj.modules.admin.entity.SysRole;

/**
 * 角色 Mapper（07 §2 {@code sys_role} 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
}