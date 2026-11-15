package com.xinfei.xfdj.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * C 端用户 Mapper（07 §2 `user` 表）。
 *
 * <p>归 xfdj-user 模块所有；跨模块不得直接注入，须经 {@code UserApi} 接口。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
