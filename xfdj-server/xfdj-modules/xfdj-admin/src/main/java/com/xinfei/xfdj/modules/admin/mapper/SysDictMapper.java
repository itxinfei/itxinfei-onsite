package com.xinfei.xfdj.modules.admin.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.admin.entity.SysDict;

/**
 * 数据字典 Mapper（07 §2 {@code sys_dict} 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {
}