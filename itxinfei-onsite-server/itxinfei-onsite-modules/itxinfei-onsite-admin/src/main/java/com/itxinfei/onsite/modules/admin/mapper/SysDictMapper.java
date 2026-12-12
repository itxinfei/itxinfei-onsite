/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：数据字典 Mapper（07 §2 sys_dict 表）。
 */
package com.itxinfei.onsite.modules.admin.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.admin.entity.SysDict;

/**
 * 数据字典 Mapper（07 §2 {@code sys_dict} 表）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {
}