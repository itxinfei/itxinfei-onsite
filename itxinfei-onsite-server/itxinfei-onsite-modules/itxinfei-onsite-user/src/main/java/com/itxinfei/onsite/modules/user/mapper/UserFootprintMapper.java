/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户浏览足迹 Mapper（07 v1.23 §2 user_footprint 表）。
 */
package com.itxinfei.onsite.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.user.entity.UserFootprint;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户浏览足迹 Mapper（07 v1.23 §2 {@code user_footprint} 表）。
 *
 * <p>归 itxinfei-onsite-user 模块所有；仅本模块 Service 注入，跨模块不得直接使用（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface UserFootprintMapper extends BaseMapper<UserFootprint> {
}
