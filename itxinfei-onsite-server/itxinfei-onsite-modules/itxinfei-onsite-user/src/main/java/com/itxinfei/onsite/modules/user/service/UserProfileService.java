/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：个人资料服务（08 §2.9 个人中心 profile 接口）。
 */
package com.itxinfei.onsite.modules.user.service;

import com.itxinfei.onsite.modules.user.dto.ProfileUpdateReq;
import com.itxinfei.onsite.modules.user.dto.UserProfileResp;

/**
 * 个人资料服务（08 §2.9 个人中心 profile 接口）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface UserProfileService {

    /** 查询当前登录用户个人资料。 */
    UserProfileResp getProfile(Long userId);

    /** 修改当前登录用户个人资料（昵称/头像/性别）。 */
    void updateProfile(Long userId, ProfileUpdateReq req);
}
