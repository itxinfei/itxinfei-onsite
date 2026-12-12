/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：个人资料服务实现（08 §2.9）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;
import com.itxinfei.onsite.modules.user.dto.ProfileUpdateReq;
import com.itxinfei.onsite.modules.user.dto.UserProfileResp;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.error.UserErrorCode;
import com.itxinfei.onsite.modules.user.service.UserProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 个人资料服务实现（08 §2.9）。
 *
 * <p>用户数据经 {@link UserApi} 跨模块操作；mobile 脱敏返回（13 安全 / 19 数据分级）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserApi userApi;

    public UserProfileServiceImpl(UserApi userApi) {
        this.userApi = userApi;
    }

    @Override
    public UserProfileResp getProfile(Long userId) {
        UserDTO user = userApi.getById(userId);
        if (user == null) {
            throw new BusinessException(UserErrorCode.TOKEN_INVALID);
        }
        return toResp(user);
    }

    @Override
    @Transactional
    public void updateProfile(Long userId, ProfileUpdateReq req) {
        UserDTO user = userApi.getById(userId);
        if (user == null) {
            throw new BusinessException(UserErrorCode.TOKEN_INVALID);
        }
        // 仅更新可改字段：昵称/头像/性别；手机号、实名信息不经此接口变更
        if (req.nickname() != null) {
            user.setNickname(req.nickname());
        }
        if (req.avatar() != null) {
            user.setAvatar(req.avatar());
        }
        if (req.gender() != null) {
            user.setGender(req.gender());
        }
        userApi.updateById(user);
    }

    private UserProfileResp toResp(UserDTO user) {
        return new UserProfileResp(
                String.valueOf(user.getId()),
                maskMobile(user.getMobile()),
                user.getNickname(),
                user.getAvatar(),
                user.getGender(),
                user.getRealName(),
                user.getFaceVerify(),
                user.getRegisterCityId(),
                user.getFirstLoginAt(),
                user.getLastLoginAt()
        );
    }

    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 7) {
            return "***";
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }
}
