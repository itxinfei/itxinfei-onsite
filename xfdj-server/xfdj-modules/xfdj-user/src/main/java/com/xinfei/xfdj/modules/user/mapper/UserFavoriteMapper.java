package com.xinfei.xfdj.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.user.entity.UserFavorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 技师收藏 Mapper（07 §2 {@code user_favorite} 表）。
 *
 * <p>归 xfdj-user 模块所有；仅本模块 Service 注入，跨模块不得直接使用（AGENTS §6.1）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {
}
