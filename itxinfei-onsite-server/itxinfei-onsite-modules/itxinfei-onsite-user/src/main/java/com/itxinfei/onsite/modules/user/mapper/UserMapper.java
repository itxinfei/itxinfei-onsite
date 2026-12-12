/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端用户 Mapper（07 §2 `user` 表）。
 */
package com.itxinfei.onsite.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * C 端用户 Mapper（07 §2 `user` 表）。
 *
 * <p>归 itxinfei-onsite-user 模块所有；跨模块不得直接注入，须经 {@code UserApi} 接口。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
