/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：UserApi 实现：委托 UserMapper，封装用户域基础操作。
 */
package com.itxinfei.onsite.modules.user.api.impl;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.api.dto.NotificationDTO;
import com.itxinfei.onsite.modules.user.api.dto.UserAddressDTO;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;
import com.itxinfei.onsite.modules.user.entity.Notification;
import com.itxinfei.onsite.modules.user.entity.User;
import com.itxinfei.onsite.modules.user.entity.UserAddress;
import com.itxinfei.onsite.modules.user.entity.UserFavorite;
import com.itxinfei.onsite.modules.user.mapper.NotificationMapper;
import com.itxinfei.onsite.modules.user.mapper.UserAddressMapper;
import com.itxinfei.onsite.modules.user.mapper.UserFavoriteMapper;
import com.itxinfei.onsite.modules.user.mapper.UserMapper;

/**
 * {@link UserApi} 实现：委托 UserMapper，封装用户域基础操作。
 *
 * <p>实体 ↔ 契约 DTO 转换收敛在本类（O-77：跨模块只暴露 DTO，实体不外泄）。
 *
 * @author itxinfei-onsite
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
    public UserDTO getById(Long id) {
        return toDto(userMapper.selectById(id));
    }

    @Override
    public UserDTO getByOpenid(String openid) {
        return toDto(userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getWechatOpenid, openid)));
    }

    @Override
    public UserDTO getByMobile(String mobile) {
        return toDto(userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getMobile, mobile)));
    }

    @Override
    public void insert(UserDTO user) {
        User entity = new User();
        BeanUtils.copyProperties(user, entity);
        userMapper.insert(entity);
    }

    @Override
    public void updateById(UserDTO user) {
        User entity = new User();
        BeanUtils.copyProperties(user, entity);
        userMapper.updateById(entity);
    }

    @Override
    public UserAddressDTO getAddressById(Long id) {
        UserAddress address = userAddressMapper.selectById(id);
        if (address == null) {
            return null;
        }
        UserAddressDTO dto = new UserAddressDTO();
        BeanUtils.copyProperties(address, dto);
        return dto;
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
    public List<NotificationDTO> listAnnouncements(Long userId, int limit) {
        // 仅系统(2)/活动(3)类型（14 §3 notification_type 种子 id121/133）
        List<Notification> notifications = notificationMapper.selectList(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getRecipientType, 1)
                        .eq(Notification::getRecipientId, userId)
                        .in(Notification::getType, 2, 3)
                        .orderByDesc(Notification::getCreatedAt)
                        .last("LIMIT " + limit));
        return notifications.stream().map(n -> {
            NotificationDTO dto = new NotificationDTO();
            BeanUtils.copyProperties(n, dto);
            return dto;
        }).toList();
    }

    /** 实体 → DTO，null 安全（查询无记录时）。 */
    private UserDTO toDto(User user) {
        if (user == null) {
            return null;
        }
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);
        return dto;
    }
}
