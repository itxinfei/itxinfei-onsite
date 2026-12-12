/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：服务类目 Mapper（07 §2.4 `category` 表）。
 */
package com.itxinfei.onsite.modules.catalog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.catalog.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 服务类目 Mapper（07 §2.4 `category` 表）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}