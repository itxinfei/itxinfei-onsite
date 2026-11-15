package com.xinfei.xfdj.modules.user.service;

import com.xinfei.xfdj.modules.user.dto.ProfileUpdateReq;
import com.xinfei.xfdj.modules.user.dto.UserProfileResp;

/**
 * 个人资料服务（08 §2.9 个人中心 profile 接口）。
 *
 * @author xfdj
 * @since 1.0.0
 */
public interface UserProfileService {

    /** 查询当前登录用户个人资料。 */
    UserProfileResp getProfile(Long userId);

    /** 修改当前登录用户个人资料（昵称/头像/性别）。 */
    void updateProfile(Long userId, ProfileUpdateReq req);
}
