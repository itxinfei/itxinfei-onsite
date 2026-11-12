package com.xinfei.xfdj.modules.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.auth.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * C 端用户 Mapper（07 §2 `user` 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
