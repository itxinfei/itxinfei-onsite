package com.xinfei.xfdj.modules.user.api.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinfei.xfdj.modules.user.api.UserApi;
import com.xinfei.xfdj.modules.user.entity.User;
import com.xinfei.xfdj.modules.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

/**
 * {@link UserApi} 实现：委托 UserMapper，封装用户域基础操作。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Service
public class UserApiImpl implements UserApi {

    private final UserMapper userMapper;

    public UserApiImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User getByOpenid(String openid) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getWechatOpenid, openid));
    }

    @Override
    public User getByMobile(String mobile) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getMobile, mobile));
    }

    @Override
    public void insert(User user) {
        userMapper.insert(user);
    }

    @Override
    public void updateById(User user) {
        userMapper.updateById(user);
    }
}
