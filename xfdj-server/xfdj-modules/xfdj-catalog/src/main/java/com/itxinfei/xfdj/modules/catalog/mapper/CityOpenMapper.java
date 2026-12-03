/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：城市开通 Mapper。
 */
package com.itxinfei.xfdj.modules.catalog.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.xfdj.modules.catalog.entity.CityOpen;

/**
 * 城市开通 Mapper。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface CityOpenMapper extends BaseMapper<CityOpen> {
}