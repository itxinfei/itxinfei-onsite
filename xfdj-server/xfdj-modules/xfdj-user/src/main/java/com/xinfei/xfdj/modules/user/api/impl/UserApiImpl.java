package com.xinfei.xfdj.modules.user.api.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinfei.xfdj.modules.user.api.UserApi;
import com.xinfei.xfdj.modules.user.entity.Notification;
import com.xinfei.xfdj.modules.user.entity.User;
import com.xinfei.xfdj.modules.user.entity.UserAddress;
import com.xinfei.xfdj.modules.user.entity.UserFavorite;
import com.xinfei.xfdj.modules.user.mapper.NotificationMapper;
import com.xinfei.xfdj.modules.user.mapper.UserAddressMapper;
import com.xinfei.xfdj.modules.user.mapper.UserFavoriteMapper;
import com.xinfei.xfdj.modules.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * {@link UserApi} 实现：委托 UserMapper，封装用户域基础操作。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Service
public class UserApiImpl implements UserApi {

    private final UserMapper userMapper;
    private final UserAddressMapper userAddressMapper;
    private final UserFavoriteMapper userFavoriteMapper;
    private final NotificationMapper notificationMapper;

    public UserApiImpl(UserMapper userMapper, UserAddressMapper userAddressMapper,
                       UserFavoriteMapper userFavoriteMapper, NotificationMapper notificationMapper) {
        this.userMapper = userMapper;
        this.userAddressMapper = userAddressMapper;
        this.userFavoriteMapper = userFavoriteMapper;
        this.notificationMapper = notificationMapper;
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

    @Override
    public UserAddress getAddressById(Long id) {
        return userAddressMapper.selectById(id);
    }

    @Override
    public List<Long> listFavoriteTherapistIds(Long userId) {
        return userFavoriteMapper.selectList(
                        new LambdaQueryWrapper<UserFavorite>()
                                .select(UserFavorite::getTherapistId)
                                .eq(UserFavorite::getUserId, userId))
                .stream()
                .map(UserFavorite::getTherapistId)
                .toList();
    }

    @Override
    public List<Notification> listAnnouncements(Long userId, int limit) {
        // 仅系统(2)/活动(3)类型（14 §3 notification_type 种子 id121/133）
        return notificationMapper.selectList(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getRecipientType, 1)
                        .eq(Notification::getRecipientId, userId)
                        .in(Notification::getType, 2, 3)
                        .orderByDesc(Notification::getCreatedAt)
                        .last("LIMIT " + limit));
    }
}
